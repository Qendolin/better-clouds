package com.qendolin.betterclouds.mixin.required;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.qendolin.betterclouds.rendering.CloudRenderCoordinator;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/CloudStatus;Lcom/mojang/renderpearl/api/commands/RenderPass;)V", at = @At("HEAD"), cancellable = true)
    public void skipRender(CloudStatus cloudStatus, RenderPass renderPass, CallbackInfo ci) {
        if (CloudRenderCoordinator.instance.replaceClouds) {
            ci.cancel();
        }
    }
}
