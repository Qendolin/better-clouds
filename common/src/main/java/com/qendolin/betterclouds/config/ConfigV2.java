package com.qendolin.betterclouds.config;

import com.google.gson.*;
import com.qendolin.betterclouds.compat.BigGlobeCompat;
import com.qendolin.betterclouds.compat.MiddleEarthCompat;
import com.qendolin.betterclouds.config.condition.AlwaysCondition;
import com.qendolin.betterclouds.config.condition.PresetCondition;
import com.qendolin.betterclouds.config.preset.*;
import dev.isxander.yacl3.api.Binding;
import dev.isxander.yacl3.api.NameableEnum;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;
import net.minecraft.IdentifierException;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.*;
import java.util.function.Supplier;

@EqualsAndHashCode
public class ConfigV2 {
    public static final String DEFAULT_PRESET_TITLE = "Default";
    public static final InstanceCreator<ConfigV2> INSTANCE_CREATOR = _ -> new ConfigV2();
    public static final RegistryKeySerializer REGISTRY_KEY_SERIALIZER = new RegistryKeySerializer();

    @SerialEntry
    public boolean editable = true;
    @SerialEntry
    public int migrationVersion = 0;
    @SerialEntry
    public boolean enabled = true;
    @SerialEntry
    public List<CloudPreset> savedPresets = new ArrayList<>();
    @SerialEntry
    public List<ConditionalPreset> conditionalPresets = new ArrayList<>();
    @SerialEntry
    public int selectedPreset = 0;

    @SerialEntry
    public int transitionTime = 100;
    @SerialEntry
    public int transitionCooldown = 200;

    @EqualsAndHashCode.Exclude
    private CloudPreset interpolatedPreset = null;

    /**
     * this is a hack to use YACL's StateManager getters to compare the value of an option in a cloud preset's to another
     * arbitrarily without using a direct reference to the cloud preset's field
     * */
    @EqualsAndHashCode.Exclude
    private transient CloudPreset presetOverride = null;

    @EqualsAndHashCode.Exclude
    private int transitionCooldownTimer = 0;
    @EqualsAndHashCode.Exclude
    private CloudPreset lastActivePreset = null;

    public static List<ResourceKey<DimensionType>> getDefaultDimensions() {
        return List.of(
                BuiltinDimensionTypes.OVERWORLD,
                BigGlobeCompat.DIMENSION_KEY,
                MiddleEarthCompat.DIMENSION_KEY
        );
    }

    /**
     * This method is now only called on freshly created configs
     * */
    public void loadDefaultPresets() {
        loadDefaultPreset(PresetLoader.CLOUD, savedPresets);
        loadDefaultConditions();
        selectedPreset = Math.clamp(selectedPreset, 0, savedPresets.size() - 1);
    }

    private void loadDefaultConditions() {
        Map<String, CloudPreset> savedByTitle = new HashMap<>();
        for (CloudPreset preset : savedPresets) {
            if (preset.title != null) savedByTitle.put(preset.title, preset);
        }

        Map<String, PresetCondition> defaults = PresetLoader.CLOUD.defaultConditions();
        List<ConditionalPreset> rebuilt = new ArrayList<>();
        HashSet<String> usedKeys = new HashSet<>();

        for (Map.Entry<String, PresetCondition> entry : defaults.entrySet()) {
            String title = entry.getKey();
            CloudPreset saved = savedByTitle.get(title);
            if (saved == null) continue;
            ConditionalPreset existing = findConditionalPreset(title);
            if (existing != null && saved.editable) {
                if (existing.condition == null) existing.condition = entry.getValue().copy();
                rebuilt.add(existing);
            } else {
                PresetCondition condition = entry.getValue() == null ? new AlwaysCondition() : entry.getValue().copy();
                rebuilt.add(new ConditionalPreset(title, condition));
            }
            usedKeys.add(title);
        }

        for (ConditionalPreset conditional : conditionalPresets) {
            if (conditional == null || conditional.presetKey == null) continue;
            if (usedKeys.contains(conditional.presetKey)) continue;
            CloudPreset saved = savedByTitle.get(conditional.presetKey);
            if (saved == null) continue;
            if (conditional.condition == null) conditional.condition = new AlwaysCondition();
            rebuilt.add(conditional);
            usedKeys.add(conditional.presetKey);
        }

        conditionalPresets = rebuilt;
    }

    public <T extends AbstractPresetConfig> void loadDefaultPreset(
            PresetLoader<T> loader,
            List<T> presets
    ) {
        Map<String, T> defaults = loader.defaultPresets();
        presets.removeIf(preset -> !preset.editable);
        presets.addAll(defaults.values());
        HashSet<String> seen = new HashSet<>();
        presets.removeIf(preset -> preset.title != null && !seen.add(preset.title));
    }

    /**
     * this is a hack to use YACL's StateManager getters to compare the value of an option in a cloud preset's to another
     * arbitrarily without using a direct reference to the cloud preset's field
     * */
    public <T> T withPreset(CloudPreset preset, Supplier<T> action) {
        CloudPreset previous = presetOverride;
        presetOverride = preset;
        try {
            return action.get();
        } finally {
            presetOverride = previous;
        }
    }

    /**
     * stupid hack: to ensure that unchanged options in conditional presets stay unchanged,
     * default preset changes are propagated up to conditional presets so that unchanged
     * values remain the same
     * <br><br>
     * the main issue with this approach is that if the new default value matches a conditional
     * preset's old modified value, the modified value will become unmodified and be overridden on
     * next default value change
     * <br><br>
     * the fix for this is to manually keep track of whether the value is set or not,
     * but this is hell to implement
     * */
    public <T> void propagateDefaultPresetChange(Binding<T> binding, T previousValue, T newValue) {
        CloudPreset defaultPreset = CloudPresetSerializer.defaultPreset(this);
        if (defaultPreset == null || selectedCloudPreset() != defaultPreset) return;
        if (Objects.equals(previousValue, newValue)) return;

        for (CloudPreset preset : savedPresets) {
            if (preset == defaultPreset) continue;
            T value = withPreset(preset, binding::getValue);
            if (!Objects.equals(value, previousValue)) continue;
            withPreset(preset, () -> {
                binding.setValue(newValue);
                return null;
            });
        }
    }

    @NotNull
    public CloudPreset selectedCloudPreset() {
        if (presetOverride != null) return presetOverride;
        if (savedPresets.isEmpty()) {
            savedPresets.add(fallbackPreset());
            selectedPreset = 0;
        }
        selectedPreset = Math.clamp(selectedPreset, 0, savedPresets.size() - 1);
        return savedPresets.get(selectedPreset);
    }

    public ConditionalPreset findConditionalPreset(String presetTitle) {
        if (presetTitle == null) return null;
        for (ConditionalPreset conditional : conditionalPresets) {
            if (presetTitle.equals(conditional.presetKey)) return conditional;
        }
        return null;
    }

    public ConditionalPreset conditionalPresetFor(CloudPreset preset) {
        return preset == null ? null : findConditionalPreset(preset.title);
    }

    public CloudPreset findSavedPreset(String presetTitle) {
        if (presetTitle == null) return null;
        for (CloudPreset preset : savedPresets) {
            if (presetTitle.equals(preset.title)) return preset;
        }
        return null;
    }

    public PresetCondition selectedCondition() {
        ConditionalPreset conditional = conditionalPresetFor(selectedCloudPreset());
        return conditional != null && conditional.condition != null ? conditional.condition : new AlwaysCondition();
    }

    public void setSelectedCondition(PresetCondition condition) {
        CloudPreset selected = selectedCloudPreset();
        ConditionalPreset conditional = findConditionalPreset(selected.title);
        if (conditional == null) {
            conditional = new ConditionalPreset(selected.title, condition);
            conditionalPresets.add(conditional);
        } else {
            conditional.condition = condition;
        }
    }

    private CloudPreset fallbackPreset() {
        CloudPreset preset = PresetLoader.CLOUD.defaultPresets().get(DEFAULT_PRESET_TITLE);
        return preset != null ? preset : CloudPreset.builder().build();
    }

    private CloudPreset activePreset() {
        if (savedPresets.isEmpty() || conditionalPresets.isEmpty()) {
            loadDefaultPresets();
            selectedPreset = 0;
        }
        for (ConditionalPreset conditional : conditionalPresets) {
            PresetCondition condition = conditional.condition == null ? new AlwaysCondition() : conditional.condition;
            if (!condition.shouldApply()) continue;
            CloudPreset preset = findSavedPreset(conditional.presetKey);
            if (preset != null) return preset;
        }
        CloudPreset defaultPreset = findSavedPreset(DEFAULT_PRESET_TITLE);
        if (defaultPreset != null) return defaultPreset;
        return savedPresets.getFirst();
    }

    @NotNull
    public CloudPreset preset() {
        if (savedPresets.isEmpty()) {
            if (interpolatedPreset == null) {
                interpolatedPreset = fallbackPreset().copy();
            }
            return interpolatedPreset;
        }
        if (interpolatedPreset == null) {
            interpolatedPreset = activePreset().copy();
            return interpolatedPreset;
        }
        return interpolatedPreset;
    }

    public void tickPreset() {
        if (lastActivePreset != null) ConfigTransition.approach(interpolatedPreset, lastActivePreset, transitionTime);
        if (transitionCooldownTimer-- > 0) return;
        var ap = activePreset();
        if (lastActivePreset == null) interpolatedPreset = ap.copy();
        if (!ap.equals(lastActivePreset)) transitionCooldownTimer = transitionCooldown;
        lastActivePreset = ap;
    }

    public enum TimeSource implements NameableEnum {
        WORLD, PLAYTIME, RENDERER;

        @Override
        public Component getDisplayName() {
            return Component.translatable("betterclouds.config.entry.timeSource.option." + name().toLowerCase());
        }
    }

    public static class RegistryKeySerializer implements JsonSerializer<ResourceKey<DimensionType>>, JsonDeserializer<ResourceKey<DimensionType>> {
        public RegistryKeySerializer() {
        }

        @Override
        public ResourceKey<DimensionType> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isString())
                throw new JsonParseException("RegistryKey must be a string");
            try {
                Identifier id = Identifier.parse(json.getAsString());
                return ResourceKey.create(Registries.DIMENSION_TYPE, id);
            } catch (IdentifierException e) {
                throw new JsonParseException("Invalid RegistryKey: " + e.getMessage());
            }
        }

        @Override
        public JsonElement serialize(ResourceKey<DimensionType> src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.identifier().toString());
        }
    }
}
