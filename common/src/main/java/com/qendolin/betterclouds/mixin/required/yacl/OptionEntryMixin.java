package com.qendolin.betterclouds.mixin.required.yacl;

import com.qendolin.betterclouds.mixin.duck.OptionDuck;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.gui.OptionListWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = OptionListWidget.OptionEntry.class, remap = false)
public class OptionEntryMixin {
    @Shadow
    @Final
    public Option<?> option;

    @Inject(method = "isViewable", at = @At("HEAD"), cancellable = true)
    private void betterclouds$hideHiddenOption(CallbackInfoReturnable<Boolean> cir) {
        if (option instanceof OptionDuck d && d.betterclouds$isHidden()) {
            cir.setReturnValue(false);
        }
    }
}
