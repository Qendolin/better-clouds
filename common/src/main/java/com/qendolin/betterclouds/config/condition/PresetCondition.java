package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.config.ConfigV2;
import dev.isxander.yacl3.api.Option;
import net.minecraft.network.chat.Component;

public interface PresetCondition {
    boolean shouldApply();

    PresetCondition copy();

    Option<?> getOptionGUI(ConfigV2 config);

    Component summary();
}
