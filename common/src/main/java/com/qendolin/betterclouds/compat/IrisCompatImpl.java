package com.qendolin.betterclouds.compat;

import net.irisshaders.iris.Iris;
import net.irisshaders.iris.pipeline.*;
import net.irisshaders.iris.pipeline.programs.*;

public class IrisCompatImpl extends IrisCompat {
    private static final String INCOMPATIBLE_ERROR = "Incompatible Iris version for Better Clouds, please report this issue to Better Clouds. Details: ";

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

    public void bindFramebuffer() {
        WorldRenderingPipeline pipeline = getPipeline();
        if (!(pipeline instanceof IrisRenderingPipeline corePipeline)) {
            return;
        }


    }
}
