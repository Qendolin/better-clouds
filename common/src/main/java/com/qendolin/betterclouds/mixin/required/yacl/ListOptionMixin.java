package com.qendolin.betterclouds.mixin.required.yacl;

import com.qendolin.betterclouds.mixin.duck.ListOptionDuck;
import dev.isxander.yacl3.api.ListOptionEntry;
import dev.isxander.yacl3.impl.ListOptionImpl;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import java.util.function.Predicate;

@Mixin(ListOptionImpl.class)
public class ListOptionMixin implements ListOptionDuck {
    @Mutable
    @Shadow
    @Final
    private boolean collapsed;
    @Unique
    private boolean betterclouds$forceExpanded;

    @Override
    public void betterclouds$setCollapsed(boolean collapsed) {
        this.collapsed = collapsed;
    }

    @Override
    public void betterclouds$setForceExpanded(boolean forceExpanded) {
        this.betterclouds$forceExpanded = forceExpanded;
    }

    @Override
    public boolean betterclouds$forceExpanded() {
        return betterclouds$forceExpanded;
    }
}
