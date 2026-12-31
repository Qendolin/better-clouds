package com.qendolin.betterclouds.config.preset;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.condition.*;
import com.qendolin.betterclouds.config.preset.old.NoisePresetConfig;
import com.qendolin.betterclouds.config.preset.old.ShaderPresetConfig;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.*;
import org.jspecify.annotations.NonNull;

import java.io.BufferedReader;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class PresetLoader<T extends AbstractPresetConfig> implements PreparableReloadListener {
    public static final PresetLoader<CloudPreset> CLOUD = new PresetLoader<>(
            "cloud_presets",
            "betterclouds/cloud_presets.json",
            new TypeToken<Map<String, CloudPreset>>() {
            }.getType()
    );
    public static final PresetLoader<ShaderPresetConfig> SHADER = new PresetLoader<>(
            "shader_presets",
            "betterclouds/shader_presets.json",
            new TypeToken<Map<String, ShaderPresetConfig>>() {
            }.getType()
    );
    public static final PresetLoader<NoisePresetConfig> NOISE = new PresetLoader<>(
            "noise_presets",
            "betterclouds/noise_presets.json",
            new TypeToken<Map<String, NoisePresetConfig>>() {
            }.getType()
    );
    public static final List<PresetLoader<?>> ALL_PRESETS = List.of(CLOUD, SHADER, NOISE);

    public final Identifier id;
    public final Identifier resourceId;
    private final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.LENIENT)
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .registerTypeAdapter(CloudPreset.class, CloudPreset.INSTANCE_CREATOR)
            .registerTypeAdapter(ShaderPresetConfig.class, ShaderPresetConfig.INSTANCE_CREATOR)
            .registerTypeAdapter(NoisePresetConfig.class, NoisePresetConfig.INSTANCE_CREATOR)
            .registerTypeAdapter(PresetCondition.class, PresetConditions.ADAPTER)
            .create();
    private final Type gsonType;
    private Map<String, T> presets = null;
    private Map<String, PresetCondition> presetConditions = null;

    private Runnable onApply;

    public PresetLoader(String id, String resourceId, Type gsonType) {
        this.id = Identifier.fromNamespaceAndPath(BetterCloudsStatic.MODID, id);
        this.resourceId = Identifier.fromNamespaceAndPath(BetterCloudsStatic.MODID, resourceId);
        this.gsonType = gsonType;
    }

    public Map<String, T> defaultPresets() {
        if (presets == null) return Map.of();
        return new LinkedHashMap<>(presets);
    }

    public Map<String, PresetCondition> defaultConditions() {
        if (presetConditions == null) return Map.of();
        return new LinkedHashMap<>(presetConditions);
    }

    @Override
    public @NonNull CompletableFuture<Void> reload(SharedState store, @NonNull Executor loadExecutor, PreparationBarrier helper, @NonNull Executor applyExecutor) {
        ResourceManager manager = store.resourceManager();
        return loadWithConditions(manager, loadExecutor).thenCompose(helper::wait).thenCompose(this::apply);
    }

    public CompletableFuture<Map<String, T>> load(ResourceManager manager, Executor executor) {
        return loadWithConditions(manager, executor).thenApply(LoadedPresets::presets);
    }

    private CompletableFuture<LoadedPresets<T>> loadWithConditions(ResourceManager manager, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, T> mergedPresets = new LinkedHashMap<>();
            Map<String, PresetCondition> mergedConditions = new LinkedHashMap<>();
            for (Resource resource : manager.getResourceStack(resourceId)) {
                try (BufferedReader reader = resource.openAsReader()) {
                    JsonElement root = JsonParser.parseReader(reader);
                    Map<String, T> presets = GSON.fromJson(root, gsonType);
                    if (presets == null) continue;

                    if (this == CLOUD) {
                        JsonObject rootObject = root != null && root.isJsonObject() ? root.getAsJsonObject() : null;
                        for (Map.Entry<String, T> entry : presets.entrySet()) {
                            T preset = entry.getValue();
                            if (preset == null) continue;
                            String title = preset.title == null ? "" : preset.title;
                            PresetCondition condition = new AlwaysCondition();
                            JsonElement presetElement = rootObject != null ? rootObject.get(entry.getKey()) : null;
                            if (presetElement != null && presetElement.isJsonObject()) {
                                JsonElement conditionElement = presetElement.getAsJsonObject().get("apply_condition");
                                if (conditionElement != null && !conditionElement.isJsonNull()) {
                                    condition = GSON.fromJson(conditionElement, PresetCondition.class);
                                }
                            }
                            mergedPresets.put(title, preset);
                            mergedConditions.put(title, condition == null ? new AlwaysCondition() : condition);
                        }
                    } else {
                        mergedPresets.putAll(presets);
                    }
                } catch (Exception exception) {
                    try (PackResources source = resource.source()) {
                        BetterCloudsStatic.getLogger().warn(
                                "Failed to parse {} in {} in pack '{}' ({})",
                                id,
                                resourceId,
                                source.location().title(),
                                source.packId(),
                                exception
                        );
                    }
                }
            }

            mergedPresets.values().removeAll(Collections.singleton(null));
            mergedConditions.keySet().removeIf(key -> !mergedPresets.containsKey(key));

            if (this != CLOUD) {
                for (Map.Entry<String, T> entry : mergedPresets.entrySet()) {
                    entry.getValue().editable = false;
                    if (entry.getValue() instanceof KeyedPresetConfig keyed) {
                        keyed.setKey(entry.getKey());
                    }
                }

                try {
                    // make default preset editable
                    mergedPresets.get("default").editable = true;
                    BetterCloudsStatic.getLogger().debug("Default preset was loaded");
                } catch (NullPointerException e) {
                    BetterCloudsStatic.getLogger().warn("No default preset loaded?");
                }
            }

            return new LoadedPresets<>(mergedPresets, mergedConditions);
        }, executor);
    }

    public CompletableFuture<Void> apply(Map<String, T> data) {
        return apply(new LoadedPresets<>(data, Map.of()));
    }

    public void runOnPresetsLoaded(Runnable r) {
        if (presets == null || presets.isEmpty()) this.onApply = r;
        else r.run();
    }

    private CompletableFuture<Void> apply(LoadedPresets<T> data) {
        presets = data.presets();
        presetConditions = data.conditions();
        if (onApply != null) {
            onApply.run();
            onApply = null;
        }
        return CompletableFuture.completedFuture(null);
    }

    private record LoadedPresets<T>(Map<String, T> presets, Map<String, PresetCondition> conditions) {
    }
}
