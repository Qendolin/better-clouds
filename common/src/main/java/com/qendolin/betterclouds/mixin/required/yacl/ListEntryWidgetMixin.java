package com.qendolin.betterclouds.mixin.required.yacl;

import com.qendolin.betterclouds.mixin.duck.ListOptionDuck;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.ListOptionEntry;
import dev.isxander.yacl3.gui.TooltipButtonWidget;
import dev.isxander.yacl3.gui.controllers.ListEntryWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ListEntryWidget.class, remap = false)
public class ListEntryWidgetMixin {
    @Shadow
    @Final
    private TooltipButtonWidget removeButton;
    @Shadow
    @Final
    private ListOption<?> listOption;
    @Shadow
    @Final
    private ListOptionEntry<?> listOptionEntry;

    @Inject(method = "updateButtonStates", at = @At("RETURN"))
    private void betterclouds$updateRemoveButton(CallbackInfo ci) {
        if (listOption instanceof ListOptionDuck duck && !duck.betterclouds$canRemove(listOptionEntry)) {
            removeButton.active = false;
        }
    }
}
