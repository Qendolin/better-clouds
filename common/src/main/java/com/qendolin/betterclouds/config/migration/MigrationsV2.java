package com.qendolin.betterclouds.config.migration;

import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.config.ConfigV2;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.PresetLoader;
import com.qendolin.betterclouds.config.preset.old.ShaderPresetConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MigrationsV2 {
    private static final List<Consumer<ConfigV2>> MIGRATIONS = new ArrayList<>();

    static {
        MIGRATIONS.add(config -> PresetLoader.CLOUD.runOnPresetsLoaded(config::loadDefaultPresets));
    }

    public static void migrate(ConfigV2 config) {
        try {
            while (config.migrationVersion < MIGRATIONS.size()) {
                MIGRATIONS.get(config.migrationVersion++).accept(config);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to migrate config at version " + config.migrationVersion, e);
        }
    }

    public static void applyConfigV1(ConfigV1 configV1) {
        var configV2 = ConfigManager.instance();
        configV2.enabled = configV1.enabled;
        configV2.savedPresets.clear();
        for (ShaderPresetConfig p : configV1.presets) {
            var newPreset = getCloudPreset(configV1, p);
            newPreset.title = p.title;
            newPreset.description = p.description;
            configV2.savedPresets.add(newPreset);
        }
    }

    private static CloudPreset getCloudPreset(ConfigV1 configV1, ShaderPresetConfig sp) {
        return CloudPreset.builder()
                .sereneSeasonsConfig(configV1.sereneSeasonsConfig)
                .randomPlacement(configV1.randomPlacement)
                .fuzziness(configV1.fuzziness)
                .yRange(configV1.yRange)
                .yOffset(configV1.yOffset)
                .bottomSparsity(configV1.bottomSparsity)
                .sparsity(configV1.sparsity)
                .spacing(configV1.spacing)
                .sizeXZ(configV1.sizeXZ)
                .sizeY(configV1.sizeY)
                .travelSpeed(configV1.travelSpeed)
                .windEffectFactor(configV1.windEffectFactor)
                .windSpeedFactor(configV1.windSpeedFactor)
                .colorVariationFactor(configV1.colorVariationFactor)
                .celestialBodyHalo(configV1.celestialBodyHalo)
                .sunHaloSizeMultiplier(configV1.sunHaloSizeMultiplier)
                .moonHaloSizeMultiplier(configV1.moonHaloSizeMultiplier)
                .nearCloudFade(configV1.nearCloudFade)
                .chunkSize(configV1.chunkSize)
                .samplingScale(configV1.samplingScale)
                .scaleFalloffMin(configV1.scaleFalloffMin)
                .usePersistentBuffers(configV1.usePersistentBuffers)
                .useFrustumCulling(configV1.useFrustumCulling)
                .useSamplerCaching(configV1.useSamplerCaching)
                .irisSupport(configV1.irisSupport)
                .cloudOverride(configV1.cloudOverride)
                .depthTest(configV1.depthTest)
                .enabledDimensions(configV1.enabledDimensions)
                .cloudsDisabledMessageEnabled(configV1.cloudsDisabledMessageEnabled)
                .upscaleResolutionFactor(sp.upscaleResolutionFactor)
                .timeSource(configV1.timeSource)
                .gamma(sp.gamma)
                .sunPathAngle(sp.sunPathAngle)
                .sunriseStartTime(sp.sunriseStartTime)
                .sunriseEndTime(sp.sunriseEndTime)
                .sunsetStartTime(sp.sunsetStartTime)
                .sunsetEndTime(sp.sunsetEndTime)
                .dayBrightness(sp.dayBrightness)
                .nightBrightness(sp.nightBrightness)
                .saturation(sp.saturation)
                .opacity(sp.opacity)
                .topColorRed(sp.topColorRed)
                .topColorGreen(sp.topColorGreen)
                .topColorBlue(sp.topColorBlue)
                .bottomColorRed(sp.bottomColorRed)
                .bottomColorGreen(sp.bottomColorGreen)
                .bottomColorBlue(sp.bottomColorBlue)
                .colorTransitionEnd(sp.colorTransitionEnd)
                .worldCurvatureSize(sp.worldCurvatureSize)
                .noiseOctaves(configV1.noisePreset().octaves)
                .build();
    }
}
