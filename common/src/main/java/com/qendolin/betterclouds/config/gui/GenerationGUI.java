package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.mixin.duck.ListOptionDuck;
import com.qendolin.betterclouds.mixin.runtime.SimpleOptionAccessor;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.gui.controllers.cycling.EnumController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Supplier;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class GenerationGUI {
    public final ConfigCategory category;
    public Component configLabelString = Component.translatable("betterclouds.config.entry.noiseOctaves.label.valid", "");

    public GenerationGUI(Config defaults, Config config) {
        final Supplier<Options> options = () -> Minecraft.getInstance().options;
        int defaultDistance = ((SimpleOptionAccessor) (Object) options.get().cloudRange()).getInitialValue();

        LabelOption configInvalidLabel = LabelOption.createBuilder()
                .state(StateManager.createInstant(
                        configLabelString,
                        () -> configLabelString,
                        s -> configLabelString = s
                ))
                .build();
        ListOption<String> noiseBuilder = ListOption.<String>createBuilder()
                .name(groupLabel("noise.builder"))
                .description(OptionDescription.of(groupDescription("noise.builder")))
                .state(StateManager.createSimple(
                        defaults.preset().octavesToStringList(),
                        () -> config.selectedCloudPreset().octavesToStringList(),
                        l -> configInvalidLabel.requestSet(Component.translatable(
                                config.selectedCloudPreset().octavesFromStringList(l) ? "betterclouds.config.entry.noiseOctaves.label.valid" :
                                        "betterclouds.config.entry.noiseOctaves.label.invalid",
                                formatLastException()
                        ))
                ))
                .listener((option, _) -> option.applyValue())
                .controller(StringControllerBuilder::create)
                .collapsed(false)
                .minimumNumberOfEntries(1)
                .maximumNumberOfEntries(10)
                .initial("")
                .build();
        ((ListOptionDuck) noiseBuilder).betterclouds$setForceExpanded(true);

        category = ConfigCategory.createBuilder()
                .name(categoryLabel("generation"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("generation.visual"))
                        .options(List.of(
                                createOption(float.class, "randomPlacement")
                                        .binding(defaults.preset().randomPlacement, () -> config.selectedCloudPreset().randomPlacement, val -> config.selectedCloudPreset().randomPlacement = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "cloudiness")
                                        .binding(defaults.preset().cloudiness, () -> config.selectedCloudPreset().cloudiness, val -> config.selectedCloudPreset().cloudiness = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "fuzziness")
                                        .binding(defaults.preset().fuzziness, () -> config.selectedCloudPreset().fuzziness, val -> config.selectedCloudPreset().fuzziness = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "sparsity")
                                        .binding(defaults.preset().sparsity, () -> config.selectedCloudPreset().sparsity, val -> config.selectedCloudPreset().sparsity = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "yRange")
                                        .binding(defaults.preset().yRange, () -> config.selectedCloudPreset().yRange, val -> config.selectedCloudPreset().yRange = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 265, 1))
                                        .build(),
                                createOption(float.class, "yOffset")
                                        .binding(defaults.preset().yOffset, () -> config.selectedCloudPreset().yOffset, val -> config.selectedCloudPreset().yOffset = val)
                                        .customController(opt -> new FloatSliderController(opt, -384, 256, 8))
                                        .build(),
                                createOption(Config.TimeSource.class, "timeSource")
                                        .binding(defaults.preset().timeSource, () -> config.selectedCloudPreset().timeSource, val -> config.selectedCloudPreset().timeSource = val)
                                        .customController(opt -> new EnumController<>(opt, Config.TimeSource.class))
                                        .build(),
                                createOption(float.class, "bottomSparsity")
                                        .binding(defaults.preset().bottomSparsity, () -> config.selectedCloudPreset().bottomSparsity, val -> config.selectedCloudPreset().bottomSparsity = val)
                                        .customController(opt -> new FloatSliderController(opt, 0f, 1f, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "spacing")
                                        .binding(defaults.preset().spacing, () -> config.selectedCloudPreset().spacing, val -> config.selectedCloudPreset().spacing = val)
                                        .customController(opt -> new FloatSliderController(opt, 2, 64, 0.25f))
                                        .build(),
                                createOption(float.class, "samplingScale")
                                        .binding(defaults.preset().samplingScale, () -> config.selectedCloudPreset().samplingScale, val -> config.selectedCloudPreset().samplingScale = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.25f, 4, 0.01f, ConfigGUI::formatAsTimes))
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("generation.performance"))
                        .options(List.of(
                                createOption(int.class, "cloudDistance")
                                        .instant(true)
                                        .binding(defaultDistance,
                                                () -> options.get().cloudRange().get(), val -> options.get().cloudRange().set(val))
                                        .customController(opt -> new IntegerSliderController(opt, 1, Math.max(defaultDistance, 128), 1, ConfigGUI::formatAsChunks))
                                        .build(),
                                createOption(int.class, "chunkSize")
                                        .binding(defaults.preset().chunkSize, () -> config.selectedCloudPreset().chunkSize, val -> config.selectedCloudPreset().chunkSize = val)
                                        .customController(opt -> new IntegerSliderController(opt, 16, 128, 8))
                                        .build()
                        ))
                        .build())
                .group(noiseBuilder)
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("noise.builder"))
                        .option(configInvalidLabel)
                        .build())
                .build();
    }

    private static String formatLastException() {
        return CloudPreset.lastException != null ? CloudPreset.lastException.getMessage() : "";
    }
}
