package com.qendolin.betterclouds.config;

import com.google.gson.*;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.compat.BigGlobeCompat;
import com.qendolin.betterclouds.compat.MiddleEarthCompat;
import com.qendolin.betterclouds.config.condition.AlwaysCondition;
import com.qendolin.betterclouds.config.condition.PresetCondition;
import com.qendolin.betterclouds.config.preset.AbstractPresetConfig;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.ConditionalPreset;
import com.qendolin.betterclouds.config.preset.PresetLoader;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@EqualsAndHashCode
public class Config {
    public static final String DEFAULT_PRESET_KEY = "default";
    public static final InstanceCreator<Config> INSTANCE_CREATOR = _ -> new Config();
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

    /**
     * Transition duration in ticks (0 - 200, i.e. 0 - 10 seconds).
     */
    @SerialEntry
    public int transitionTime = 100;

    @EqualsAndHashCode.Exclude
    private CloudPreset interpolatedPreset = null;

    public void loadDefaultPresets() {
        if (PresetLoader.CLOUD.defaultPresets().isEmpty()) {
            BetterCloudsStatic.getLogger().info("{} not loaded yet, waiting for next resource load", PresetLoader.CLOUD.id);
            return;
        }

        loadDefaultPreset(PresetLoader.CLOUD, savedPresets);
        for (CloudPreset preset : savedPresets) {
            if (preset.key == null) {
                preset.key = preset.title;
            }
        }
        loadDefaultConditions();
        selectedPreset = Math.clamp(selectedPreset, 0, savedPresets.size() - 1);
    }

    private void loadDefaultConditions() {
        Map<String, CloudPreset> savedByKey = new HashMap<>();
        for (CloudPreset preset : savedPresets) {
            if (preset.key != null) savedByKey.put(preset.key, preset);
        }

        Map<String, PresetCondition> defaults = PresetLoader.CLOUD.defaultConditions();
        List<ConditionalPreset> rebuilt = new ArrayList<>();
        HashSet<String> usedKeys = new HashSet<>();

        for (Map.Entry<String, PresetCondition> entry : defaults.entrySet()) {
            String key = entry.getKey();
            CloudPreset saved = savedByKey.get(key);
            if (saved == null) continue;
            ConditionalPreset existing = findConditionalPreset(key);
            if (existing != null && saved.editable) {
                if (existing.condition == null) existing.condition = entry.getValue().copy();
                rebuilt.add(existing);
            } else {
                PresetCondition condition = entry.getValue() == null ? new AlwaysCondition() : entry.getValue().copy();
                rebuilt.add(new ConditionalPreset(key, condition));
            }
            usedKeys.add(key);
        }

        for (ConditionalPreset conditional : conditionalPresets) {
            if (conditional == null || conditional.presetKey == null) continue;
            if (usedKeys.contains(conditional.presetKey)) continue;
            CloudPreset saved = savedByKey.get(conditional.presetKey);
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
        presets.removeIf(preset -> preset.key != null && !seen.add(preset.key));
    }

    @NotNull
    public CloudPreset selectedCloudPreset() {
        if (savedPresets.isEmpty()) {
            CloudPreset fallback = fallbackPreset();
            selectedPreset = 0;
            return fallback;
        }
        selectedPreset = Math.clamp(selectedPreset, 0, savedPresets.size() - 1);
        return savedPresets.get(selectedPreset);
    }

    public ConditionalPreset findConditionalPreset(String presetKey) {
        if (presetKey == null) return null;
        for (ConditionalPreset conditional : conditionalPresets) {
            if (presetKey.equals(conditional.presetKey)) return conditional;
        }
        return null;
    }

    public ConditionalPreset conditionalPresetFor(CloudPreset preset) {
        return preset == null ? null : findConditionalPreset(preset.key);
    }

    public CloudPreset findSavedPreset(String presetKey) {
        if (presetKey == null) return null;
        for (CloudPreset preset : savedPresets) {
            if (presetKey.equals(preset.key)) return preset;
        }
        return null;
    }

    public PresetCondition selectedCondition() {
        ConditionalPreset conditional = conditionalPresetFor(selectedCloudPreset());
        return conditional != null && conditional.condition != null ? conditional.condition : new AlwaysCondition();
    }

    public void setSelectedCondition(PresetCondition condition) {
        CloudPreset selected = selectedCloudPreset();
        if (selected.key == null) selected.key = selected.title;
        ConditionalPreset conditional = findConditionalPreset(selected.key);
        if (conditional == null) {
            conditional = new ConditionalPreset(selected.key, condition);
            conditionalPresets.add(conditional);
        } else {
            conditional.condition = condition;
        }
    }

    private CloudPreset fallbackPreset() {
        CloudPreset preset = PresetLoader.CLOUD.defaultPresets().get(DEFAULT_PRESET_KEY);
        return preset != null ? preset : CloudPreset.builder().build();
    }

    private CloudPreset activePreset() {
        for (ConditionalPreset conditional : conditionalPresets.reversed()) {
            PresetCondition condition = conditional.condition == null ? new AlwaysCondition() : conditional.condition;
            if (!condition.shouldApply()) continue;
            CloudPreset preset = findSavedPreset(conditional.presetKey);
            if (preset != null) return preset;
        }
        CloudPreset defaultPreset = findSavedPreset(DEFAULT_PRESET_KEY);
        return defaultPreset != null ? defaultPreset : fallbackPreset();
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
        ConfigTransition.approach(interpolatedPreset, activePreset(), transitionTime);
    }

    public static List<ResourceKey<DimensionType>> getDefaultDimensions() {
        return List.of(
                BuiltinDimensionTypes.OVERWORLD,
                BigGlobeCompat.DIMENSION_KEY,
                MiddleEarthCompat.DIMENSION_KEY);
    }

    public enum TimeSource implements NameableEnum {
        WORLD, PLAYTIME, RENDERER;

        @Override
        public Component getDisplayName() {
            return Component.translatable("betterclouds.config.entry.timeSource.option." + name().toLowerCase());
        }
    }

    public static class RegistryKeySerializer implements JsonSerializer<ResourceKey<DimensionType>>, JsonDeserializer<ResourceKey<DimensionType>> {
        RegistryKeySerializer() {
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
