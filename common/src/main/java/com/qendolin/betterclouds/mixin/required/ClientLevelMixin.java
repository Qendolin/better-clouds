package com.qendolin.betterclouds.mixin.required;

import com.qendolin.betterclouds.config.ConfigManager;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(at = @At("TAIL"), method = "tickTime")
    private void afterTick(CallbackInfo ci) {
        ConfigManager.instance().tickPreset();
    }
}
