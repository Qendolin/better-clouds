package com.qendolin.betterclouds.config;
    
import com.qendolin.betterclouds.config.preset.CloudPreset;
import net.minecraft.util.Mth;
    
// generated from scripts/generate-config-code.py    
public class ConfigTransition {
    public static void approach(CloudPreset from, CloudPreset to, float transitionTime) {
        to.applyCondition = from.applyCondition;
        to.sereneSeasonsConfig = from.sereneSeasonsConfig;
        to.migrationVersion += (int) (Math.floor(1 - Math.pow(to.migrationVersion - from.migrationVersion, 1 / transitionTime) * (to.migrationVersion - from.migrationVersion)) + Math.signum(to.migrationVersion - from.migrationVersion));
        to.enabled = from.enabled;
        to.randomPlacement += (float) (1 - Math.pow(to.randomPlacement - from.randomPlacement, 1 / transitionTime) * (to.randomPlacement - from.randomPlacement));
        to.cloudiness += (float) (1 - Math.pow(to.cloudiness - from.cloudiness, 1 / transitionTime) * (to.cloudiness - from.cloudiness));
        to.fuzziness += (float) (1 - Math.pow(to.fuzziness - from.fuzziness, 1 / transitionTime) * (to.fuzziness - from.fuzziness));
        to.yRange += (float) (1 - Math.pow(to.yRange - from.yRange, 1 / transitionTime) * (to.yRange - from.yRange));
        to.yOffset += (float) (1 - Math.pow(to.yOffset - from.yOffset, 1 / transitionTime) * (to.yOffset - from.yOffset));
        to.bottomSparsity += (float) (1 - Math.pow(to.bottomSparsity - from.bottomSparsity, 1 / transitionTime) * (to.bottomSparsity - from.bottomSparsity));
        to.sparsity += (float) (1 - Math.pow(to.sparsity - from.sparsity, 1 / transitionTime) * (to.sparsity - from.sparsity));
        to.spacing += (float) (1 - Math.pow(to.spacing - from.spacing, 1 / transitionTime) * (to.spacing - from.spacing));
        to.sizeXZ += (float) (1 - Math.pow(to.sizeXZ - from.sizeXZ, 1 / transitionTime) * (to.sizeXZ - from.sizeXZ));
        to.sizeY += (float) (1 - Math.pow(to.sizeY - from.sizeY, 1 / transitionTime) * (to.sizeY - from.sizeY));
        to.travelSpeed += (float) (1 - Math.pow(to.travelSpeed - from.travelSpeed, 1 / transitionTime) * (to.travelSpeed - from.travelSpeed));
        to.windEffectFactor += (float) (1 - Math.pow(to.windEffectFactor - from.windEffectFactor, 1 / transitionTime) * (to.windEffectFactor - from.windEffectFactor));
        to.windSpeedFactor += (float) (1 - Math.pow(to.windSpeedFactor - from.windSpeedFactor, 1 / transitionTime) * (to.windSpeedFactor - from.windSpeedFactor));
        to.colorVariationFactor += (float) (1 - Math.pow(to.colorVariationFactor - from.colorVariationFactor, 1 / transitionTime) * (to.colorVariationFactor - from.colorVariationFactor));
        to.celestialBodyHalo = from.celestialBodyHalo;
        to.sunHaloSizeMultiplier += (float) (1 - Math.pow(to.sunHaloSizeMultiplier - from.sunHaloSizeMultiplier, 1 / transitionTime) * (to.sunHaloSizeMultiplier - from.sunHaloSizeMultiplier));
        to.moonHaloSizeMultiplier += (float) (1 - Math.pow(to.moonHaloSizeMultiplier - from.moonHaloSizeMultiplier, 1 / transitionTime) * (to.moonHaloSizeMultiplier - from.moonHaloSizeMultiplier));
        to.nearCloudFade = from.nearCloudFade;
        to.chunkSize += (int) (Math.floor(1 - Math.pow(to.chunkSize - from.chunkSize, 1 / transitionTime) * (to.chunkSize - from.chunkSize)) + Math.signum(to.chunkSize - from.chunkSize));
        to.samplingScale += (float) (1 - Math.pow(to.samplingScale - from.samplingScale, 1 / transitionTime) * (to.samplingScale - from.samplingScale));
        to.scaleFalloffMin += (float) (1 - Math.pow(to.scaleFalloffMin - from.scaleFalloffMin, 1 / transitionTime) * (to.scaleFalloffMin - from.scaleFalloffMin));
        to.fogRangeFactor += (float) (1 - Math.pow(to.fogRangeFactor - from.fogRangeFactor, 1 / transitionTime) * (to.fogRangeFactor - from.fogRangeFactor));
        to.fogDensityFactor += (float) (1 - Math.pow(to.fogDensityFactor - from.fogDensityFactor, 1 / transitionTime) * (to.fogDensityFactor - from.fogDensityFactor));
        to.fogEndFactor += (float) (1 - Math.pow(to.fogEndFactor - from.fogEndFactor, 1 / transitionTime) * (to.fogEndFactor - from.fogEndFactor));
        to.usePersistentBuffers = from.usePersistentBuffers;
        to.useFrustumCulling = from.useFrustumCulling;
        to.useSamplerCaching = from.useSamplerCaching;
        to.irisSupport = from.irisSupport;
        to.cloudOverride = from.cloudOverride;
        to.depthTest = from.depthTest;
        to.cloudsDisabledMessageEnabled = from.cloudsDisabledMessageEnabled;
        to.upscaleResolutionFactor += (float) (1 - Math.pow(to.upscaleResolutionFactor - from.upscaleResolutionFactor, 1 / transitionTime) * (to.upscaleResolutionFactor - from.upscaleResolutionFactor));
        to.gamma += (float) (1 - Math.pow(to.gamma - from.gamma, 1 / transitionTime) * (to.gamma - from.gamma));
        to.sunPathAngle += (float) (1 - Math.pow(to.sunPathAngle - from.sunPathAngle, 1 / transitionTime) * (to.sunPathAngle - from.sunPathAngle));
        to.sunriseStartTime += (int) (Math.floor(1 - Math.pow(to.sunriseStartTime - from.sunriseStartTime, 1 / transitionTime) * (to.sunriseStartTime - from.sunriseStartTime)) + Math.signum(to.sunriseStartTime - from.sunriseStartTime));
        to.sunriseEndTime += (int) (Math.floor(1 - Math.pow(to.sunriseEndTime - from.sunriseEndTime, 1 / transitionTime) * (to.sunriseEndTime - from.sunriseEndTime)) + Math.signum(to.sunriseEndTime - from.sunriseEndTime));
        to.sunsetStartTime += (int) (Math.floor(1 - Math.pow(to.sunsetStartTime - from.sunsetStartTime, 1 / transitionTime) * (to.sunsetStartTime - from.sunsetStartTime)) + Math.signum(to.sunsetStartTime - from.sunsetStartTime));
        to.sunsetEndTime += (int) (Math.floor(1 - Math.pow(to.sunsetEndTime - from.sunsetEndTime, 1 / transitionTime) * (to.sunsetEndTime - from.sunsetEndTime)) + Math.signum(to.sunsetEndTime - from.sunsetEndTime));
        to.dayBrightness += (float) (1 - Math.pow(to.dayBrightness - from.dayBrightness, 1 / transitionTime) * (to.dayBrightness - from.dayBrightness));
        to.nightBrightness += (float) (1 - Math.pow(to.nightBrightness - from.nightBrightness, 1 / transitionTime) * (to.nightBrightness - from.nightBrightness));
        to.saturation += (float) (1 - Math.pow(to.saturation - from.saturation, 1 / transitionTime) * (to.saturation - from.saturation));
        to.opacity += (float) (1 - Math.pow(to.opacity - from.opacity, 1 / transitionTime) * (to.opacity - from.opacity));
        to.opacityFactor += (float) (1 - Math.pow(to.opacityFactor - from.opacityFactor, 1 / transitionTime) * (to.opacityFactor - from.opacityFactor));
        to.opacityExponent += (float) (1 - Math.pow(to.opacityExponent - from.opacityExponent, 1 / transitionTime) * (to.opacityExponent - from.opacityExponent));
        to.topColorRed += (float) (1 - Math.pow(to.topColorRed - from.topColorRed, 1 / transitionTime) * (to.topColorRed - from.topColorRed));
        to.topColorGreen += (float) (1 - Math.pow(to.topColorGreen - from.topColorGreen, 1 / transitionTime) * (to.topColorGreen - from.topColorGreen));
        to.topColorBlue += (float) (1 - Math.pow(to.topColorBlue - from.topColorBlue, 1 / transitionTime) * (to.topColorBlue - from.topColorBlue));
        to.bottomColorRed += (float) (1 - Math.pow(to.bottomColorRed - from.bottomColorRed, 1 / transitionTime) * (to.bottomColorRed - from.bottomColorRed));
        to.bottomColorGreen += (float) (1 - Math.pow(to.bottomColorGreen - from.bottomColorGreen, 1 / transitionTime) * (to.bottomColorGreen - from.bottomColorGreen));
        to.bottomColorBlue += (float) (1 - Math.pow(to.bottomColorBlue - from.bottomColorBlue, 1 / transitionTime) * (to.bottomColorBlue - from.bottomColorBlue));
        to.colorTransitionEnd += (float) (1 - Math.pow(to.colorTransitionEnd - from.colorTransitionEnd, 1 / transitionTime) * (to.colorTransitionEnd - from.colorTransitionEnd));
        to.worldCurvatureSize += (int) (Math.floor(1 - Math.pow(to.worldCurvatureSize - from.worldCurvatureSize, 1 / transitionTime) * (to.worldCurvatureSize - from.worldCurvatureSize)) + Math.signum(to.worldCurvatureSize - from.worldCurvatureSize));
    }
}
