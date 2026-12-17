package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.Config;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.gui.controllers.BooleanController;
import net.minecraft.network.chat.Component;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class CommonGUI {
    public final ConfigCategory category;

    public CommonGUI(Config defaults, Config config) {
        category = ConfigCategory.createBuilder()
                .name(categoryLabel("common"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("common"))
                        .option(createOption(boolean.class, "enabled")
                                .binding(defaults.preset().enabled, () -> config.preset().enabled, val -> config.preset().enabled = val)
                                .customController(opt -> new BooleanController(opt, val -> Component.translatable(LANG_KEY_PREFIX + ".entry.enabled." + val), false))
                                .build())
                        .build())
                .build();
    }
}
