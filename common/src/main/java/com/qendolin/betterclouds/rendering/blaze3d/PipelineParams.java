package com.qendolin.betterclouds.rendering.blaze3d;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.compat.DhCompat;
import com.qendolin.betterclouds.compat.IrisCompat;
import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.config.preset.CloudPreset;

public record PipelineParams(boolean celestialBodyHalo, boolean nearCloudFade, boolean iris,
                             boolean distantHorizons, boolean reverseZ, boolean zNeg1To1,
                             boolean worldCurvature, boolean depthTest) {
    private static PipelineParams prevParams;

    public static PipelineParams get() {
        if (prevParams == null) {
            prevParams = newParameters();
            BetterCloudsStatic.getLogger().info("Initial pipeline parameters: {}", prevParams);
        }
        return prevParams;
    }

    private static PipelineParams newParameters() {
        CloudPreset options = ConfigManager.preset();
        return new PipelineParams(
                options.celestialBodyHalo, options.nearCloudFade,
                IrisCompat.instance.isShadersEnabled(),
                DhCompat.instance.getDepthTexture() != null,
                Blaze3DRenderer.isReverseZ(),
                DhCompat.instance.getDepthTexture() != null && DhCompat.instance.isZNeg1To1(),
                options.worldCurvatureSize != 0,
                options.depthTest
        );
    }

    public static boolean paramsChanged() {
        PipelineParams currentParams = newParameters();
        boolean changed = !currentParams.equals(prevParams);
        prevParams = currentParams;
        return changed;
    }
}