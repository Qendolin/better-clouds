package com.qendolin.betterclouds.mixin.required.yacl;

import com.google.common.collect.ImmutableSet;
import com.qendolin.betterclouds.mixin.duck.SetOverrideDuck;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.impl.LabelOptionImpl;
import dev.isxander.yacl3.impl.OptionImpl;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Collection;
import java.util.function.Function;

@SuppressWarnings("UnstableApiUsage")
@Mixin(LabelOptionImpl.class)
public abstract class LabelOptionMixin extends OptionImpl<Component> implements SetOverrideDuck {
    @Unique
    private boolean betterclouds$override;

    public LabelOptionMixin(@NotNull Component name, @NotNull Function<Component, OptionDescription> componentOptionDescriptionFunction, @NotNull Function<Option<Component>, Controller<Component>> controlGetter, @NotNull StateManager<Component> stateManager, boolean available, ImmutableSet<OptionFlag> flags, @NotNull Collection<OptionEventListener<Component>> optionEventListeners) {
        super(name, componentOptionDescriptionFunction, controlGetter, stateManager, available, flags, optionEventListeners);
    }

    @Override
    public void betterclouds$applyOverride() {
        betterclouds$override = true;
    }

    @Override
    public boolean changed() {
        if (!betterclouds$override)
            return super.changed();
        return false;
    }
}
