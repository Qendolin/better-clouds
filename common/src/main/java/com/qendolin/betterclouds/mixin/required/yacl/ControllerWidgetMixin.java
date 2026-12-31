package com.qendolin.betterclouds.mixin.required.yacl;

import com.qendolin.betterclouds.mixin.duck.OptionDuck;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ControllerWidget.class, remap = false)
public abstract class ControllerWidgetMixin {
    @Shadow
    @Final
    protected Controller<?> control;

    @Inject(method = "getValueColor", at = @At("HEAD"), cancellable = true)
    private void betterclouds$getColor(CallbackInfoReturnable<Integer> cir) {
        if (!control.option().available()) return;
        if (!(control.option() instanceof OptionDuck duck)) return;
        ChatFormatting color = duck.betterclouds$getColor();
        if (color == null) return;
        cir.setReturnValue(0xFF000000 | TextColor.fromLegacyFormat(color).getValue());
    }
}
