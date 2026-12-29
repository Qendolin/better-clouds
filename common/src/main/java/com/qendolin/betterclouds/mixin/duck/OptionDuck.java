package com.qendolin.betterclouds.mixin.duck;

import dev.isxander.yacl3.api.OptionDescription;
import net.minecraft.ChatFormatting;

import java.util.function.Supplier;

public interface OptionDuck {
    void betterclouds$setDescription(OptionDescription description);

    void betterclouds$appendToDescription(OptionDescription description);

    void betterclouds$setHidden(boolean hidden);

    boolean betterclouds$isHidden();

    void betterclouds$setColorSupplier(Supplier<ChatFormatting> colorSupplier);

    ChatFormatting betterclouds$getColor();
}
