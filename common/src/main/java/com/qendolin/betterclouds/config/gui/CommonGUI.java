package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.Config;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.gui.controllers.BooleanController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class CommonGUI {
    public final ConfigCategory category;
    public final CloudPresetGUI cloudPresetGUI;
    public final Option<Boolean> enabled;
    public final Option<Integer> transitionTime;

    public CommonGUI(Config defaults, Config config) {
        cloudPresetGUI = new CloudPresetGUI(defaults, config);

        enabled = createOption(boolean.class, "enabled")
                .binding(defaults.enabled, () -> config.enabled, val -> config.enabled = val)
                .customController(opt -> new BooleanController(opt, val -> Component.translatable(LANG_KEY_PREFIX + ".entry.enabled." + val), false))
                .build();
        transitionTime = createOption(int.class, "transitionTime")
                .binding(defaults.transitionTime, () -> config.transitionTime, val -> config.transitionTime = Math.clamp(val, 0, 200))
                .customController(opt -> new IntegerSliderController(opt, 0, 200, 2, ConfigGUI::formatAsSeconds))
                .build();
        cloudPresetGUI.addGlobalOptions(enabled, transitionTime);

        List<Option<?>> activePresetOptions = List.of(
                cloudPresetGUI.selectedPreset,
                cloudPresetGUI.presetTitle,
                cloudPresetGUI.description,
                cloudPresetGUI.copyPresetButton,
                cloudPresetGUI.removePresetButton,
                cloudPresetGUI.presetConfigEval
        );
        List<Option<?>> conditionGroupOptions = new ArrayList<>(cloudPresetGUI.conditionOptions);

        category = ConfigCategory.createBuilder()
                .name(categoryLabel("common"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("common"))
                        .options(List.of(enabled, transitionTime))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("activePreset"))
                        .options(activePresetOptions)
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("condition"))
                        .options(conditionGroupOptions)
                        .build())
                .group(cloudPresetGUI.conditionalPresets)
                .build();
    }
}
