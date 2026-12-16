package com.qendolin.betterclouds.config;
    
import com.qendolin.betterclouds.config.preset.CloudPreset;
import net.minecraft.util.Mth;
    
class ConfigInterpolator {
    public static void interpolate(CloudPreset from, CloudPreset to, float progress, CloudPreset out) {
        out.sereneSeasonsConfig = to.sereneSeasonsConfig;
        out.migrationVersion = Mth.lerpInt(progress, from.migrationVersion, to.migrationVersion);
        out.enabled = to.enabled;
        out.randomPlacement = Mth.lerp(progress, from.randomPlacement, to.randomPlacement);
        out.fuzziness = Mth.lerp(progress, from.fuzziness, to.fuzziness);
        out.yRange = Mth.lerp(progress, from.yRange, to.yRange);
        out.yOffset = Mth.lerp(progress, from.yOffset, to.yOffset);
        out.bottomSparsity = Mth.lerp(progress, from.bottomSparsity, to.bottomSparsity);
        out.sparsity = Mth.lerp(progress, from.sparsity, to.sparsity);
        out.spacing = Mth.lerp(progress, from.spacing, to.spacing);
        out.sizeXZ = Mth.lerp(progress, from.sizeXZ, to.sizeXZ);
        out.sizeY = Mth.lerp(progress, from.sizeY, to.sizeY);
        out.travelSpeed = Mth.lerp(progress, from.travelSpeed, to.travelSpeed);
        out.windEffectFactor = Mth.lerp(progress, from.windEffectFactor, to.windEffectFactor);
        out.windSpeedFactor = Mth.lerp(progress, from.windSpeedFactor, to.windSpeedFactor);
        out.colorVariationFactor = Mth.lerp(progress, from.colorVariationFactor, to.colorVariationFactor);
        out.celestialBodyHalo = to.celestialBodyHalo;
        out.sunHaloSizeMultiplier = Mth.lerp(progress, from.sunHaloSizeMultiplier, to.sunHaloSizeMultiplier);
        out.moonHaloSizeMultiplier = Mth.lerp(progress, from.moonHaloSizeMultiplier, to.moonHaloSizeMultiplier);
        out.nearCloudFade = to.nearCloudFade;
        out.chunkSize = Mth.lerpInt(progress, from.chunkSize, to.chunkSize);
        out.samplingScale = Mth.lerp(progress, from.samplingScale, to.samplingScale);
        out.scaleFalloffMin = Mth.lerp(progress, from.scaleFalloffMin, to.scaleFalloffMin);
        out.fogRangeFactor = Mth.lerp(progress, from.fogRangeFactor, to.fogRangeFactor);
        out.fogDensityFactor = Mth.lerp(progress, from.fogDensityFactor, to.fogDensityFactor);
        out.fogEndFactor = Mth.lerp(progress, from.fogEndFactor, to.fogEndFactor);
        out.usePersistentBuffers = to.usePersistentBuffers;
        out.useFrustumCulling = to.useFrustumCulling;
        out.useSamplerCaching = to.useSamplerCaching;
        out.irisSupport = to.irisSupport;
        out.cloudOverride = to.cloudOverride;
        out.depthTest = to.depthTest;
        out.cloudsDisabledMessageEnabled = to.cloudsDisabledMessageEnabled;
        out.upscaleResolutionFactor = Mth.lerp(progress, from.upscaleResolutionFactor, to.upscaleResolutionFactor);
        out.gamma = Mth.lerp(progress, from.gamma, to.gamma);
        out.sunPathAngle = Mth.lerp(progress, from.sunPathAngle, to.sunPathAngle);
        out.sunriseStartTime = Mth.lerpInt(progress, from.sunriseStartTime, to.sunriseStartTime);
        out.sunriseEndTime = Mth.lerpInt(progress, from.sunriseEndTime, to.sunriseEndTime);
        out.sunsetStartTime = Mth.lerpInt(progress, from.sunsetStartTime, to.sunsetStartTime);
        out.sunsetEndTime = Mth.lerpInt(progress, from.sunsetEndTime, to.sunsetEndTime);
        out.dayBrightness = Mth.lerp(progress, from.dayBrightness, to.dayBrightness);
        out.nightBrightness = Mth.lerp(progress, from.nightBrightness, to.nightBrightness);
        out.saturation = Mth.lerp(progress, from.saturation, to.saturation);
        out.opacity = Mth.lerp(progress, from.opacity, to.opacity);
        out.opacityFactor = Mth.lerp(progress, from.opacityFactor, to.opacityFactor);
        out.opacityExponent = Mth.lerp(progress, from.opacityExponent, to.opacityExponent);
        out.topColorRed = Mth.lerp(progress, from.topColorRed, to.topColorRed);
        out.topColorGreen = Mth.lerp(progress, from.topColorGreen, to.topColorGreen);
        out.topColorBlue = Mth.lerp(progress, from.topColorBlue, to.topColorBlue);
        out.bottomColorRed = Mth.lerp(progress, from.bottomColorRed, to.bottomColorRed);
        out.bottomColorGreen = Mth.lerp(progress, from.bottomColorGreen, to.bottomColorGreen);
        out.bottomColorBlue = Mth.lerp(progress, from.bottomColorBlue, to.bottomColorBlue);
        out.colorTransitionEnd = Mth.lerp(progress, from.colorTransitionEnd, to.colorTransitionEnd);
        out.worldCurvatureSize = Mth.lerpInt(progress, from.worldCurvatureSize, to.worldCurvatureSize);
    }
}
