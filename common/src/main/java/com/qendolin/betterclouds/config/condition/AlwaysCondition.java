package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.config.ConfigV2;
import dev.isxander.yacl3.api.Option;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class AlwaysCondition implements PresetCondition, WorldDependentCondition {
    @Override
    public boolean shouldApply() {
        return true;
    }

    @Override
    public PresetCondition copy() {
        return new AlwaysCondition();
    }

    @Override
    public @Nullable Option<?> getOptionGUI(ConfigV2 config) {
        return null;
    }

    @Override
    public Component summary() {
        return Component.translatable("betterclouds.config.entry.conditionType.option.always");
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof AlwaysCondition;
    }
}
