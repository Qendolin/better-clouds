package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.mixin.duck.*;
import com.qendolin.betterclouds.util.Tuple;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import net.minecraft.network.chat.Component;

import java.util.*;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class NoisePresetGUI {
    public final ListOption<String> noiseBuilder;
    public final LabelOption configInvalidLabel;

    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> noiseCategory = new ArrayList<>();

    public final List<Option<?>> noisePresetGroup = new ArrayList<>();
    private final List<Option<?>> noiseErrorMessages = new ArrayList<>();

    public Component configLabelString = Component.translatable("betterclouds.config.noisePreset.presetValid", "");

    public NoisePresetGUI(Config defaults, Config config) {
        this.configInvalidLabel = LabelOption.createBuilder()
                .state(StateManager.createInstant(
                        configLabelString,
                        () -> configLabelString,
                        s -> configLabelString = s
                ))
                .build();
        this.noiseBuilder = ListOption.<String>createBuilder()
                .name(groupLabel("noise.builder"))
                .description(OptionDescription.of(groupDescription("noise.builder")))
                .state(StateManager.createInstant(
                        defaults.preset().octavesToStringList(),
                        () -> config.preset().octavesToStringList(),
                        l -> configInvalidLabel.requestSet(Component.translatable(
                                config.preset().octavesFromStringList(l) ? "betterclouds.config.noisePreset.presetValid" :
                                        "betterclouds.config.noisePreset.presetInvalid",
                                formatLastException()
                        ))
                ))
                .listener((option, _) -> option.applyValue())
                .controller(StringControllerBuilder::create)    // todo: move cursed string manipulation into custom controller
                .collapsed(false)
                .minimumNumberOfEntries(1)
                .maximumNumberOfEntries(10)
                .initial("")
                .build();
        ((ListOptionDuck) noiseBuilder).betterclouds$setForceExpanded(true);

        noiseCategory.add(new Tuple<>(OptionGroup.createBuilder().name(groupLabel("noise.preset")), noisePresetGroup));
        noiseCategory.add(new Tuple<>(OptionGroup.createBuilder().name(groupLabel("noise.issues")), noiseErrorMessages));

        noiseErrorMessages.add(configInvalidLabel);
    }

    private static String formatLastException() {
        return CloudPreset.lastException != null ? CloudPreset.lastException.getMessage() : "";
    }
}
