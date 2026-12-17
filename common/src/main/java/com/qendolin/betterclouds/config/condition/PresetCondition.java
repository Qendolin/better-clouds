package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.config.Config;
import dev.isxander.yacl3.api.Option;

public interface PresetCondition {
    boolean shouldApply();

    PresetCondition copy();

    Option<?> getOptionGUI(Config config);
}
