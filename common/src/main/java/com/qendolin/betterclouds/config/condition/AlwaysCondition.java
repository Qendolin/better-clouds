package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.config.Config;
import dev.isxander.yacl3.api.Option;
import org.jetbrains.annotations.Nullable;

public class AlwaysCondition implements PresetCondition {
    @Override
    public boolean shouldApply() {
        return true;
    }

    @Override
    public PresetCondition copy() {
        return new AlwaysCondition();
    }

    @Override
    public @Nullable Option<?> getOptionGUI(Config config) {
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof AlwaysCondition;
    }
}
