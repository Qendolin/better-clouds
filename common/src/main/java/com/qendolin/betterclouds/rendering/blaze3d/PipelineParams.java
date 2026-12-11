package com.qendolin.betterclouds.rendering.blaze3d;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.compat.*;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.ConfigManager;
import net.minecraft.client.Minecraft;

public record PipelineParams(boolean celestialBodyHalo, boolean nearCloudFade, boolean iris,
                             boolean distantHorizons, boolean voxy, boolean reverseZ, boolean zNeg1To1,
                             boolean worldCurvature, boolean cloudsOpaque, GpuFormat colorFormat) {
    private static PipelineParams prevParams;

    public static PipelineParams get() {
        if (prevParams == null) {
            prevParams = newParameters();
            BetterCloudsStatic.getLogger().info("Initial pipeline parameters: {}", prevParams);
        }
        return prevParams;
    }

    private static PipelineParams newParameters() {
        Config options = ConfigManager.instance();
        var rt = IrisCompat.instance.getIrisRenderTarget();
        GpuFormat colorTexFormat;
        if (rt != null) {
            colorTexFormat = rt.colorTexView().texture().getFormat();
        } else {
            GpuTexture colorTexture = Minecraft.getInstance().gameRenderer.mainRenderTarget().getColorTexture();
            assert colorTexture != null;
            colorTexFormat = colorTexture.getFormat();
        }
        return new PipelineParams(
                options.celestialBodyHalo, options.nearCloudFade,
                IrisCompat.instance.isShadersEnabled(),
                DhCompat.instance.getDepthTexture() != null,
                VoxyCompat.instance.getOpaqueDepthTexture() != null,
                Blaze3DRenderer.isReverseZ(),
                DhCompat.instance.getDepthTexture() != null ? DhCompat.instance.isZNeg1To1() : VoxyCompat.instance.isZNeg1To1(),
                options.shaderPreset().worldCurvatureSize != 0,
                Blaze3DRenderer.isCloudsOpaque(),
                colorTexFormat
        );
    }

    public static boolean paramsChanged() {
        PipelineParams currentParams = newParameters();
        boolean changed = !currentParams.equals(prevParams);
        prevParams = currentParams;
        return changed;
    }
}