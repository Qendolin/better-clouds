package com.qendolin.betterclouds.mixin.required;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.qendolin.betterclouds.rendering.CloudRenderCoordinator;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GameRenderer.class, priority = 1100)
public abstract class GameRendererMixin {

    @WrapOperation(
            method = { "renderLevel" },
            at = { @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;render(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;ZLnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;Z)V"
            ) }
    )
    private void betterclouds$renderLevel(
            LevelRenderer instance,
            GraphicsResourceAllocator resourceAllocator,
            boolean renderOutline,
            CameraRenderState cameraState,
            GpuBufferSlice terrainFog,
            boolean hasPostEffects,
            Operation<Void> original
    ) {
        CloudRenderCoordinator.instance.captureMatrices(cameraState.viewRotationMatrix, cameraState.projectionMatrix);
        original.call(instance, resourceAllocator, renderOutline, cameraState, terrainFog, hasPostEffects);
    }
}
