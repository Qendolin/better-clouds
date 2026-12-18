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
    @Unique
    private Predicate<ListOptionEntry<?>> betterclouds$removePredicate;
    @Unique
    private Consumer<ListOptionEntry<?>> betterclouds$removeHandler;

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

    @Override
    public void betterclouds$setRemoveHandler(Predicate<ListOptionEntry<?>> canRemove, Consumer<ListOptionEntry<?>> onRemove) {
        this.betterclouds$removePredicate = canRemove;
        this.betterclouds$removeHandler = onRemove;
    }

    @Override
    public boolean betterclouds$canRemove(ListOptionEntry<?> entry) {
        return betterclouds$removePredicate == null || betterclouds$removePredicate.test(entry);
    }

    @Inject(method = "removeEntry", at = @At("HEAD"), cancellable = true, remap = false)
    private void betterclouds$handleRemoveEntry(ListOptionEntry<?> entry, CallbackInfo ci) {
        if (betterclouds$removeHandler == null) return;
        if (betterclouds$canRemove(entry)) {
            betterclouds$removeHandler.accept(entry);
        }
        ci.cancel();
    }
}
