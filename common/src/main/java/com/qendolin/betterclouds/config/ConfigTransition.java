package com.qendolin.betterclouds.config;
    
import com.qendolin.betterclouds.config.preset.CloudPreset;

// generated from scripts/generate-config-code.py    
public class ConfigTransition {
    public static void approach(CloudPreset from, CloudPreset to, int transitionTime) {
        to.applyCondition = from.applyCondition;
        to.sereneSeasonsConfig = from.sereneSeasonsConfig;
        to.enabled = from.enabled;
        to.randomPlacement = CloudPreset.approachFloat(from.randomPlacement, to.randomPlacement, transitionTime);
        to.cloudiness = CloudPreset.approachFloat(from.cloudiness, to.cloudiness, transitionTime);
        to.fuzziness = CloudPreset.approachFloat(from.fuzziness, to.fuzziness, transitionTime);
        to.yRange = CloudPreset.approachFloat(from.yRange, to.yRange, transitionTime);
        to.yOffset = CloudPreset.approachFloat(from.yOffset, to.yOffset, transitionTime);
        to.bottomSparsity = CloudPreset.approachFloat(from.bottomSparsity, to.bottomSparsity, transitionTime);
        to.sparsity = CloudPreset.approachFloat(from.sparsity, to.sparsity, transitionTime);
        to.spacing = CloudPreset.approachFloat(from.spacing, to.spacing, transitionTime);
        to.sizeXZ = CloudPreset.approachFloat(from.sizeXZ, to.sizeXZ, transitionTime);
        to.sizeY = CloudPreset.approachFloat(from.sizeY, to.sizeY, transitionTime);
        to.travelSpeed = CloudPreset.approachFloat(from.travelSpeed, to.travelSpeed, transitionTime);
        to.windEffectFactor = CloudPreset.approachFloat(from.windEffectFactor, to.windEffectFactor, transitionTime);
        to.windSpeedFactor = CloudPreset.approachFloat(from.windSpeedFactor, to.windSpeedFactor, transitionTime);
        to.colorVariationFactor = CloudPreset.approachFloat(from.colorVariationFactor, to.colorVariationFactor, transitionTime);
        to.celestialBodyHalo = from.celestialBodyHalo;
        to.sunHaloSizeMultiplier = CloudPreset.approachFloat(from.sunHaloSizeMultiplier, to.sunHaloSizeMultiplier, transitionTime);
        to.moonHaloSizeMultiplier = CloudPreset.approachFloat(from.moonHaloSizeMultiplier, to.moonHaloSizeMultiplier, transitionTime);
        to.nearCloudFade = from.nearCloudFade;
        to.chunkSize = CloudPreset.approachInt(from.chunkSize, to.chunkSize, transitionTime);
        to.samplingScale = CloudPreset.approachFloat(from.samplingScale, to.samplingScale, transitionTime);
        to.scaleFalloffMin = CloudPreset.approachFloat(from.scaleFalloffMin, to.scaleFalloffMin, transitionTime);
        to.fogRangeFactor = CloudPreset.approachFloat(from.fogRangeFactor, to.fogRangeFactor, transitionTime);
        to.fogDensityFactor = CloudPreset.approachFloat(from.fogDensityFactor, to.fogDensityFactor, transitionTime);
        to.fogEndFactor = CloudPreset.approachFloat(from.fogEndFactor, to.fogEndFactor, transitionTime);
        to.usePersistentBuffers = from.usePersistentBuffers;
        to.useFrustumCulling = from.useFrustumCulling;
        to.useSamplerCaching = from.useSamplerCaching;
        to.irisSupport = from.irisSupport;
        to.cloudOverride = from.cloudOverride;
        to.depthTest = from.depthTest;
        to.cloudsDisabledMessageEnabled = from.cloudsDisabledMessageEnabled;
        to.upscaleResolutionFactor = CloudPreset.approachFloat(from.upscaleResolutionFactor, to.upscaleResolutionFactor, transitionTime);
        to.gamma = CloudPreset.approachFloat(from.gamma, to.gamma, transitionTime);
        to.sunPathAngle = CloudPreset.approachFloat(from.sunPathAngle, to.sunPathAngle, transitionTime);
        to.sunriseStartTime = CloudPreset.approachInt(from.sunriseStartTime, to.sunriseStartTime, transitionTime);
        to.sunriseEndTime = CloudPreset.approachInt(from.sunriseEndTime, to.sunriseEndTime, transitionTime);
        to.sunsetStartTime = CloudPreset.approachInt(from.sunsetStartTime, to.sunsetStartTime, transitionTime);
        to.sunsetEndTime = CloudPreset.approachInt(from.sunsetEndTime, to.sunsetEndTime, transitionTime);
        to.dayBrightness = CloudPreset.approachFloat(from.dayBrightness, to.dayBrightness, transitionTime);
        to.nightBrightness = CloudPreset.approachFloat(from.nightBrightness, to.nightBrightness, transitionTime);
        to.saturation = CloudPreset.approachFloat(from.saturation, to.saturation, transitionTime);
        to.opacity = CloudPreset.approachFloat(from.opacity, to.opacity, transitionTime);
        to.opacityFactor = CloudPreset.approachFloat(from.opacityFactor, to.opacityFactor, transitionTime);
        to.opacityExponent = CloudPreset.approachFloat(from.opacityExponent, to.opacityExponent, transitionTime);
        to.topColorRed = CloudPreset.approachFloat(from.topColorRed, to.topColorRed, transitionTime);
        to.topColorGreen = CloudPreset.approachFloat(from.topColorGreen, to.topColorGreen, transitionTime);
        to.topColorBlue = CloudPreset.approachFloat(from.topColorBlue, to.topColorBlue, transitionTime);
        to.bottomColorRed = CloudPreset.approachFloat(from.bottomColorRed, to.bottomColorRed, transitionTime);
        to.bottomColorGreen = CloudPreset.approachFloat(from.bottomColorGreen, to.bottomColorGreen, transitionTime);
        to.bottomColorBlue = CloudPreset.approachFloat(from.bottomColorBlue, to.bottomColorBlue, transitionTime);
        to.colorTransitionEnd = CloudPreset.approachFloat(from.colorTransitionEnd, to.colorTransitionEnd, transitionTime);
        to.worldCurvatureSize = CloudPreset.approachInt(from.worldCurvatureSize, to.worldCurvatureSize, transitionTime);
    }
}
