package com.qendolin.betterclouds.mixin.required.yacl;

import com.qendolin.betterclouds.mixin.duck.OptionDuck;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.impl.OptionImpl;
import net.minecraft.ChatFormatting;
import org.spongepowered.asm.mixin.*;

import java.util.function.Supplier;

@Mixin(value = OptionImpl.class, remap = false)
public class OptionMixin implements OptionDuck {
    @Shadow
    private OptionDescription description;

    @Unique
    private OptionDescription betterclouds$originalDescription;
    @Unique
    private boolean betterclouds$hidden;
    @Unique
    private Supplier<ChatFormatting> betterclouds$colorSupplier;

    @Override
    public void betterclouds$setHidden(boolean hidden) {
        this.betterclouds$hidden = hidden;
    }

    @Override
    public boolean betterclouds$isHidden() {
        return betterclouds$hidden;
    }

    @Override
    public void betterclouds$setColorSupplier(Supplier<ChatFormatting> colorSupplier) {
        this.betterclouds$colorSupplier = colorSupplier;
    }

    @Override
    public ChatFormatting betterclouds$getColor() {
        return betterclouds$colorSupplier == null ? null : betterclouds$colorSupplier.get();
    }

    @Override
    public void betterclouds$setDescription(OptionDescription description) {
        this.betterclouds$originalDescription = description;
        this.description = OptionDescription.createBuilder()
                .text(this.betterclouds$originalDescription.text(), description.text())
                .customImage(this.betterclouds$originalDescription.image())
                .build();
    }

    @Override
    public void betterclouds$appendToDescription(OptionDescription description) {
        if (this.betterclouds$originalDescription == null)
            this.betterclouds$originalDescription = this.description;
        this.description = OptionDescription.createBuilder()
                .text(this.betterclouds$originalDescription.text(), description.text())
                .customImage(this.betterclouds$originalDescription.image())
                .build();
    }
}
