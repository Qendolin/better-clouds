package com.qendolin.betterclouds.config;

import com.qendolin.betterclouds.config.preset.CloudPreset;

// generated from scripts/generate-config-code.py    
public class ConfigTransition {
    public static void approach(CloudPreset current, CloudPreset target, int transitionTime) {
        current.title = target.title;
        current.description = target.description;
        current.editable = target.editable;
        current.sereneSeasonsConfig = target.sereneSeasonsConfig;
        current.randomPlacement = CloudPreset.approachFloat(current.randomPlacement, target.randomPlacement, transitionTime);
        current.cloudiness = CloudPreset.approachFloat(current.cloudiness, target.cloudiness, transitionTime);
        current.fuzziness = CloudPreset.approachFloat(current.fuzziness, target.fuzziness, transitionTime);
        current.yRange = CloudPreset.approachFloat(current.yRange, target.yRange, transitionTime);
        current.yOffset = CloudPreset.approachFloat(current.yOffset, target.yOffset, transitionTime);
        current.bottomSparsity = CloudPreset.approachFloat(current.bottomSparsity, target.bottomSparsity, transitionTime);
        current.sparsity = CloudPreset.approachFloat(current.sparsity, target.sparsity, transitionTime);
        current.spacing = CloudPreset.approachFloat(current.spacing, target.spacing, transitionTime);
        current.sizeXZ = CloudPreset.approachFloat(current.sizeXZ, target.sizeXZ, transitionTime);
        current.sizeY = CloudPreset.approachFloat(current.sizeY, target.sizeY, transitionTime);
        current.travelSpeed = CloudPreset.approachFloat(current.travelSpeed, target.travelSpeed, transitionTime);
        current.windEffectFactor = CloudPreset.approachFloat(current.windEffectFactor, target.windEffectFactor, transitionTime);
        current.windSpeedFactor = CloudPreset.approachFloat(current.windSpeedFactor, target.windSpeedFactor, transitionTime);
        current.colorVariationFactor = CloudPreset.approachFloat(current.colorVariationFactor, target.colorVariationFactor, transitionTime);
        current.celestialBodyHalo = target.celestialBodyHalo;
        current.sunHaloSizeMultiplier = CloudPreset.approachFloat(current.sunHaloSizeMultiplier, target.sunHaloSizeMultiplier, transitionTime);
        current.moonHaloSizeMultiplier = CloudPreset.approachFloat(current.moonHaloSizeMultiplier, target.moonHaloSizeMultiplier, transitionTime);
        current.nearCloudFade = target.nearCloudFade;
        current.chunkSize = CloudPreset.approachInt(current.chunkSize, target.chunkSize, transitionTime);
        current.samplingScale = CloudPreset.approachFloat(current.samplingScale, target.samplingScale, transitionTime);
        current.scaleFalloffMin = CloudPreset.approachFloat(current.scaleFalloffMin, target.scaleFalloffMin, transitionTime);
        current.timeSource = target.timeSource;
        current.usePersistentBuffers = target.usePersistentBuffers;
        current.useFrustumCulling = target.useFrustumCulling;
        current.useSamplerCaching = target.useSamplerCaching;
        current.irisSupport = target.irisSupport;
        current.cloudOverride = target.cloudOverride;
        current.depthTest = target.depthTest;
        current.enabledDimensions = target.enabledDimensions;
        current.cloudsDisabledMessageEnabled = target.cloudsDisabledMessageEnabled;
        current.upscaleResolutionFactor = CloudPreset.approachFloat(current.upscaleResolutionFactor, target.upscaleResolutionFactor, transitionTime);
        current.gamma = CloudPreset.approachFloat(current.gamma, target.gamma, transitionTime);
        current.sunPathAngle = CloudPreset.approachFloat(current.sunPathAngle, target.sunPathAngle, transitionTime);
        current.sunriseStartTime = CloudPreset.approachInt(current.sunriseStartTime, target.sunriseStartTime, transitionTime);
        current.sunriseEndTime = CloudPreset.approachInt(current.sunriseEndTime, target.sunriseEndTime, transitionTime);
        current.sunsetStartTime = CloudPreset.approachInt(current.sunsetStartTime, target.sunsetStartTime, transitionTime);
        current.sunsetEndTime = CloudPreset.approachInt(current.sunsetEndTime, target.sunsetEndTime, transitionTime);
        current.dayBrightness = CloudPreset.approachFloat(current.dayBrightness, target.dayBrightness, transitionTime);
        current.nightBrightness = CloudPreset.approachFloat(current.nightBrightness, target.nightBrightness, transitionTime);
        current.saturation = CloudPreset.approachFloat(current.saturation, target.saturation, transitionTime);
        current.opacity = CloudPreset.approachFloat(current.opacity, target.opacity, transitionTime);
        current.opacityFalloff = CloudPreset.approachFloat(current.opacityFalloff, target.opacityFalloff, transitionTime);
        current.topColorRed = CloudPreset.approachFloat(current.topColorRed, target.topColorRed, transitionTime);
        current.topColorGreen = CloudPreset.approachFloat(current.topColorGreen, target.topColorGreen, transitionTime);
        current.topColorBlue = CloudPreset.approachFloat(current.topColorBlue, target.topColorBlue, transitionTime);
        current.bottomColorRed = CloudPreset.approachFloat(current.bottomColorRed, target.bottomColorRed, transitionTime);
        current.bottomColorGreen = CloudPreset.approachFloat(current.bottomColorGreen, target.bottomColorGreen, transitionTime);
        current.bottomColorBlue = CloudPreset.approachFloat(current.bottomColorBlue, target.bottomColorBlue, transitionTime);
        current.colorTransitionEnd = CloudPreset.approachFloat(current.colorTransitionEnd, target.colorTransitionEnd, transitionTime);
        current.worldCurvatureSize = CloudPreset.approachInt(current.worldCurvatureSize, target.worldCurvatureSize, transitionTime);
        current.noiseOctaves = target.noiseOctaves;
    }
}
