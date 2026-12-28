package com.qendolin.betterclouds.mixin.required;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import com.qendolin.betterclouds.compat.IrisCompat;
import com.qendolin.betterclouds.rendering.CloudRenderCoordinator;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

// run after dh
@Mixin(value = LevelRenderer.class, priority = 900)
public abstract class LevelRendererMixin {
    @Shadow
    @Final
    private OptionsRenderState optionsRenderState;

    @Unique
    private Consumer<RenderPass> betterclouds$renderClouds;
    @Unique
    private Vec3 betterclouds$lastCameraPos;

    @Inject(at = @At("HEAD"), method = "render")
    private void captureFrustumAndCheckState(GraphicsResourceAllocator resourceAllocator, boolean renderOutline, CameraRenderState cameraState, GpuBufferSlice terrainFog, boolean hasPostEffects, CallbackInfo ci) {
        betterclouds$renderClouds = null;
        CloudRenderCoordinator.instance.replaceClouds = false;
        CloudRenderCoordinator.instance.captureFrustum(cameraState);
        CloudRenderCoordinator.instance.checkState(optionsRenderState);
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Z)V"))
    private void prepareClouds(GraphicsResourceAllocator resourceAllocator, boolean renderOutline,
                               CameraRenderState cameraState, GpuBufferSlice fogBuffer,
                               boolean consistentDepthRequired, CallbackInfo ci) {
        if (optionsRenderState.cloudStatus != CloudStatus.OFF) {
            betterclouds$lastCameraPos = cameraState.pos;
            CloudRenderCoordinator.instance.replaceClouds = CloudRenderCoordinator.instance.prepareRenderClouds(
                    render -> betterclouds$renderClouds = render, cameraState.pos, cameraState.cameraEntityPartialTicks);
        } else {
            CloudRenderCoordinator.instance.replaceClouds = false;
        }
    }

    /**
     * after opaque, before transparency
     * fixes <a href="https://github.com/Qendolin/better-clouds/issues/404">#404</a><br>
     * also before debug rendering (which clears the depth buffer to become always on top)
     * fixes <a href="https://github.com/Qendolin/better-clouds/issues/394">#394</a><br>
     * only runs if player is below cloud level
     */
    @Inject(method = "executeClassicTransparency", at = @At(value = "HEAD"))
    private void renderCloudsBeforeTransparent(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures, FeatureRenderDispatcher.PreparedFrame featureFrame, RenderPass renderPass, boolean unused, CallbackInfo ci) {
        var r = CloudRenderCoordinator.instance.renderer;
        if (betterclouds$lastCameraPos == null || betterclouds$renderClouds == null || IrisCompat.instance.isShadersEnabled())
            return;
        if (betterclouds$lastCameraPos.y > (r != null ? r.getCloudHeight() : Integer.MAX_VALUE)) return;

        Consumer<RenderPass> render = betterclouds$renderClouds;
        betterclouds$renderClouds = null;
        if (render != null)
            render.accept(renderPass instanceof FrontendRenderPass && !((FrontendRenderPassAccessor) renderPass).isClosed() ? renderPass : null);
    }

    /**
     * after transparency, before debug, only runs if player is above cloud level<br>
     * todo: implement oit
     */
    @Inject(method = "executeOutline", at = @At("TAIL"))
    private void checkRenderCloudsAfterTransparent(FeatureRenderDispatcher.PreparedFrame featureFrame, CallbackInfo ci) {
        if (featureFrame.hasAnySeeThrough()) return;
        better_clouds$renderCloudsIfNotAlready();
    }

    @Inject(method = "executeSeeThrough", at = @At("TAIL"))
    private void renderCloudsAfterTransparent(FeatureRenderDispatcher.PreparedFrame featureFrame, RenderTarget mainTarget, CallbackInfo ci) {
        better_clouds$renderCloudsIfNotAlready();
    }

    @ModifyExpressionValue(method = "lambda$addCloudsPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;shouldRenderClouds()Z"))
    private boolean cancelImprovedTransparencyCloudsPass(boolean original) {
        return !CloudRenderCoordinator.instance.replaceClouds && original;
    }

    @Unique
    private void better_clouds$renderCloudsIfNotAlready() {
        Consumer<RenderPass> render = betterclouds$renderClouds;
        betterclouds$renderClouds = null;
        if (render != null) render.accept(null);
    }

    @WrapWithCondition(method = "executeClassicTransparency", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/CloudRenderer;render(Lnet/minecraft/client/CloudStatus;Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
    private boolean renderVanillaClouds(CloudRenderer renderer, CloudStatus cloudStatus, RenderPass renderPass) {
        return !CloudRenderCoordinator.instance.replaceClouds;
    }

    @WrapWithCondition(method = "executeOit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;blitClouds(Lnet/minecraft/client/renderer/oit/OitStage;Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
    private boolean renderVanillaOitClouds(LevelRenderer levelRenderer, OitStage stage, RenderPass renderPass) {
        return !CloudRenderCoordinator.instance.replaceClouds;
    }


    @Inject(at = @At("HEAD"), method = "close")
    private void close(CallbackInfo ci) {
        CloudRenderCoordinator.instance.close();
    }
}
