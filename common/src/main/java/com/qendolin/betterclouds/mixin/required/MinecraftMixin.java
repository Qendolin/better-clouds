package com.qendolin.betterclouds.mixin.required;

import com.qendolin.betterclouds.BetterClouds;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.renderdoc.CaptureManager;
import com.qendolin.betterclouds.rendering.CloudRenderCoordinator;
import net.minecraft.client.GameLoadCookie;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    private long clientTickCount;

    @Shadow
    public abstract ResourceManager getResourceManager();

    @Shadow
    @Nullable
    public ClientLevel level;

    @Inject(
            method = "renderFrame(Z)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/device/GpuSurface;present()V", shift = At.Shift.AFTER)
    )
    private void afterSwapBuffers(boolean advanceGameTime, CallbackInfo ci) {
        CaptureManager.onSwapBuffers();
    }

    @Inject(at = @At("TAIL"), method = "tick")
    private void afterTick(CallbackInfo ci) {
        // maybe switch to accessor? this is kinda cursed but it produces the minimal amount of code change
        CloudRenderCoordinator.instance.clientTicks = clientTickCount;
        if (level != null) ConfigManager.instance().tickPreset();
    }

    @Inject(at = @At("TAIL"), method = "onResourceLoadFinished(Lnet/minecraft/client/GameLoadCookie;)V")
    private void reloadBetterCloudsRenderer(GameLoadCookie loadCookie, CallbackInfo ci) {
        if (!BetterClouds.isInitialized()) return;
        CloudRenderCoordinator.instance.reload(getResourceManager());
    }
}
