package com.qendolin.betterclouds.config;

import com.google.gson.*;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.preset.SereneSeasonsConfig;
import com.qendolin.betterclouds.config.preset.old.NoisePresetConfig;
import com.qendolin.betterclouds.config.preset.old.ShaderPresetConfig;
import com.qendolin.betterclouds.config.preset.*;
import com.qendolin.betterclouds.util.PreLaunchGuard;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@EqualsAndHashCode
public class ConfigOld {
    public static final String DEFAULT_PRESET_KEY = "default";
    public static final InstanceCreator<ConfigOld> INSTANCE_CREATOR = _ -> new ConfigOld();
    public static final Config.RegistryKeySerializer REGISTRY_KEY_SERIALIZER = new Config.RegistryKeySerializer();

    static {
        PreLaunchGuard.check();
    }

    @SerialEntry
    public final List<ShaderPresetConfig> presets = new ArrayList<>();
    @SerialEntry
    public final List<NoisePresetConfig> noisePresets = new ArrayList<>();
    @SerialEntry
    public final SereneSeasonsConfig sereneSeasonsConfig = new SereneSeasonsConfig();
    @SerialEntry
    public int migrationVersion = 0;
    @SerialEntry
    public boolean enabled = true;
    @SerialEntry
    public float randomPlacement = 1.0f;
    @SerialEntry
    public float fuzziness = 1.0f;
    @SerialEntry
    public float yRange = 64f;
    @SerialEntry
    public float yOffset = 0f;
    @SerialEntry
    public float bottomSparsity = 0f;
    @SerialEntry
    public float sparsity = 0f;
    @SerialEntry
    public float spacing = 4.2f;
    @SerialEntry
    public float sizeXZ = 16f;
    @SerialEntry
    public float sizeY = 8f;
    @SerialEntry
    public float travelSpeed = 0.03f;
    @SerialEntry
    public float windEffectFactor = 1.0f;
    @SerialEntry
    public float windSpeedFactor = 0.8f;
    @SerialEntry
    public float colorVariationFactor = 0.8f;
    @SerialEntry
    public boolean celestialBodyHalo = true;
    @SerialEntry
    public float sunHaloSizeMultiplier = 1f;
    @SerialEntry
    public float moonHaloSizeMultiplier = 1f;
    @SerialEntry
    public boolean nearCloudFade = false;
    @SerialEntry
    public int chunkSize = 64;
    @SerialEntry
    public float samplingScale = 1;
    @SerialEntry
    public float scaleFalloffMin = 0.25f;
    @SerialEntry
    public float fogRangeFactor = 1f;
    @SerialEntry
    public float fogDensityFactor = 1f;
    @SerialEntry
    public float fogEndFactor = 1f;
    @SerialEntry
    public Config.TimeSource timeSource = Config.TimeSource.WORLD;
    @SerialEntry
    public boolean usePersistentBuffers = true;
    @SerialEntry
    public boolean useFrustumCulling = true;
    @SerialEntry
    public boolean useSamplerCaching = true;
    @SerialEntry
    public boolean irisSupport = true;
    @SerialEntry
    public boolean cloudOverride = true;
    @SerialEntry
    public boolean depthTest = false;
    @SerialEntry
    public int selectedPreset = 0;
    @SerialEntry
    public int selectedNoisePreset = 0;
    @SerialEntry
    public List<ResourceKey<DimensionType>> enabledDimensions = new ArrayList<>(Config.getDefaultDimensions());
    @SerialEntry
    public boolean cloudsDisabledMessageEnabled = true;

    @SuppressWarnings("unused")
    public ConfigOld() {
    }

    @SuppressWarnings("CopyConstructorMissesField")
    public ConfigOld(ConfigOld other) {
        this.presets.addAll(other.presets.stream().map(ShaderPresetConfig::new).toList());
        this.noisePresets.addAll(other.noisePresets.stream().map(NoisePresetConfig::new).toList());
        this.sereneSeasonsConfig.transitionDays = other.sereneSeasonsConfig.transitionDays;
        this.sereneSeasonsConfig.earlySpringCloudiness = other.sereneSeasonsConfig.earlySpringCloudiness;
        this.sereneSeasonsConfig.midSpringCloudiness = other.sereneSeasonsConfig.midSpringCloudiness;
        this.sereneSeasonsConfig.lateSpringCloudiness = other.sereneSeasonsConfig.lateSpringCloudiness;
        this.sereneSeasonsConfig.earlySummerCloudiness = other.sereneSeasonsConfig.earlySummerCloudiness;
        this.sereneSeasonsConfig.midSummerCloudiness = other.sereneSeasonsConfig.midSummerCloudiness;
        this.sereneSeasonsConfig.lateSummerCloudiness = other.sereneSeasonsConfig.lateSummerCloudiness;
        this.sereneSeasonsConfig.earlyAutumnCloudiness = other.sereneSeasonsConfig.earlyAutumnCloudiness;
        this.sereneSeasonsConfig.midAutumnCloudiness = other.sereneSeasonsConfig.midAutumnCloudiness;
        this.sereneSeasonsConfig.lateAutumnCloudiness = other.sereneSeasonsConfig.lateAutumnCloudiness;
        this.sereneSeasonsConfig.earlyWinterCloudiness = other.sereneSeasonsConfig.earlyWinterCloudiness;
        this.sereneSeasonsConfig.midWinterCloudiness = other.sereneSeasonsConfig.midWinterCloudiness;
        this.sereneSeasonsConfig.lateWinterCloudiness = other.sereneSeasonsConfig.lateWinterCloudiness;
        this.migrationVersion = other.migrationVersion;
        this.enabled = other.enabled;
        this.randomPlacement = other.randomPlacement;
        this.fuzziness = other.fuzziness;
        this.yRange = other.yRange;
        this.yOffset = other.yOffset;
        this.bottomSparsity = other.bottomSparsity;
        this.sparsity = other.sparsity;
        this.spacing = other.spacing;
        this.sizeXZ = other.sizeXZ;
        this.sizeY = other.sizeY;
        this.travelSpeed = other.travelSpeed;
        this.windEffectFactor = other.windEffectFactor;
        this.windSpeedFactor = other.windSpeedFactor;
        this.colorVariationFactor = other.colorVariationFactor;
        this.celestialBodyHalo = other.celestialBodyHalo;
        this.sunHaloSizeMultiplier = other.sunHaloSizeMultiplier;
        this.moonHaloSizeMultiplier = other.moonHaloSizeMultiplier;
        this.nearCloudFade = other.nearCloudFade;
        this.chunkSize = other.chunkSize;
        this.samplingScale = other.samplingScale;
        this.scaleFalloffMin = other.scaleFalloffMin;
        this.fogRangeFactor = other.fogRangeFactor;
        this.fogDensityFactor = other.fogDensityFactor;
        this.fogEndFactor = other.fogEndFactor;
        this.timeSource = other.timeSource;
        this.usePersistentBuffers = other.usePersistentBuffers;
        this.useFrustumCulling = other.useFrustumCulling;
        this.useSamplerCaching = other.useSamplerCaching;
        this.irisSupport = other.irisSupport;
        this.cloudOverride = other.cloudOverride;
        this.depthTest = other.depthTest;
        this.selectedPreset = other.selectedPreset;
        this.selectedNoisePreset = other.selectedNoisePreset;
        this.enabledDimensions = new ArrayList<>(other.enabledDimensions);
        this.cloudsDisabledMessageEnabled = other.cloudsDisabledMessageEnabled;
    }

    public void loadDefaultPresets() {
        for (PresetLoader<?> presetLoader : PresetLoader.ALL_PRESETS) {
            if (presetLoader.defaultPresets().isEmpty()) {
                // Not initialized yet, wait for other preset file to be loaded
                BetterCloudsStatic.getLogger().info("{} not loaded yet, waiting for next resource load", presetLoader.id);
                return;
            }
        }

        BetterCloudsStatic.getLogger().info("All preset resources loaded, initializing preset config");
        loadDefaultPreset(PresetLoader.SHADER, presets);
        loadDefaultPreset(PresetLoader.NOISE, noisePresets);
        sortShaderPresets(false);
        sortNoisePresets(false);
    }

    public <T extends AbstractPresetConfig> void loadDefaultPreset(
            PresetLoader<T> loader,
            List<T> presets
    ) {
        Map<String, T> defaults = loader.defaultPresets();     // map is copied
        presets.removeIf(i -> !i.editable);
        presets.addAll(defaults.values());
        HashSet<String> seen = new HashSet<>();
        presets.removeIf(i -> i.key != null && !seen.add(i.key));
    }

    @NotNull
    public ShaderPresetConfig shaderPreset() {
        if (presets.isEmpty())
            return PresetLoader.SHADER.defaultPresets().getOrDefault(DEFAULT_PRESET_KEY, ShaderPresetConfig.EMPTY_PRESET);
        selectedPreset = java.lang.Math.clamp(selectedPreset, 0, presets.size() - 1);
        return presets.get(selectedPreset);
    }

    public void sortShaderPresets() {
        sortShaderPresets(true);
    }

    public void sortShaderPresets(boolean updateSelectedIndex) {
        ShaderPresetConfig selected = shaderPreset();
        Comparator<ShaderPresetConfig> comparator = Comparator.
                <ShaderPresetConfig, Boolean>comparing(preset -> !preset.editable)
                .thenComparing(preset -> DEFAULT_PRESET_KEY.equals(preset.key))
                .thenComparing(preset -> preset.title);
        presets.sort(comparator);
        if (updateSelectedIndex)
            selectedPreset = presets.indexOf(selected);
    }

    @NotNull
    public NoisePresetConfig noisePreset() {
        if (noisePresets.isEmpty())
            return PresetLoader.NOISE.defaultPresets().getOrDefault(DEFAULT_PRESET_KEY, NoisePresetConfig.EMPTY_PRESET);
        selectedNoisePreset = java.lang.Math.clamp(selectedNoisePreset, 0, noisePresets.size() - 1);
        return noisePresets.get(selectedNoisePreset);
    }

    public void sortNoisePresets() {
        sortNoisePresets(true);
    }

    public void sortNoisePresets(boolean updateSelectedIndex) {
        NoisePresetConfig selected = noisePreset();
        Comparator<NoisePresetConfig> comparator = Comparator.
                <NoisePresetConfig, Boolean>comparing(preset -> !preset.editable)
                .thenComparing(preset -> !DEFAULT_PRESET_KEY.equals(preset.key))
                .thenComparing(preset -> preset.title);
        noisePresets.sort(comparator);

        if (updateSelectedIndex)
            selectedNoisePreset = noisePresets.indexOf(selected);
    }

    public long getCloudTicks(Minecraft client, long clientTicks) {
        if (client.level == null) return clientTicks;
        return switch (timeSource) {
            case WORLD -> client.level.getDefaultClockTime();
            case PLAYTIME -> client.level.getGameTime();
            case RENDERER -> clientTicks;
        };
    }

    public int blockDistance() {
        return Minecraft.getInstance().options.cloudRange().get() * 16;
    }
}
