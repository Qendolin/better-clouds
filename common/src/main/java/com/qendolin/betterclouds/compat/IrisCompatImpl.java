package com.qendolin.betterclouds.compat;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.irisshaders.iris.targets.RenderFramebuffer;

import java.util.List;

public class IrisCompatImpl extends IrisCompat {

    @Override
    public boolean isShadersEnabled() {
        return Iris.getIrisConfig() != null && Iris.getIrisConfig().areShadersEnabled() && Iris.getCurrentPack().isPresent();
    }

    @Override
    public boolean isFrustumCullingDisabled() {
        WorldRenderingPipeline pipeline = Iris.getPipelineManager().getPipelineNullable();
        if (pipeline == null) return false;
        return pipeline.shouldDisableFrustumCulling();
    }

    @Override
    public WorldRenderingPipeline getPipeline() {
        return Iris.getPipelineManager().getPipelineNullable();
    }

    @Override
    public CloudRenderTarget getIrisRenderTarget() {
        WorldRenderingPipeline pipeline = getPipeline();
        if (!(pipeline instanceof IrisRenderingPipeline iris)) return null;

        RenderFramebuffer fb = iris.getWorldTargets().getFramebuffer(iris.getWorldTargetPhase());
        List<GpuTextureView> cv = fb.getColorViews();
        if (cv.isEmpty()) return null;
        return new CloudRenderTarget(cv.getFirst(), fb.getDepthView());
    }
}
