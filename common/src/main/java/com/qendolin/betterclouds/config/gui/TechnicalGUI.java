package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.compat.SereneSeasonsCompat;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.preset.SereneSeasonsConfig;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.gui.controllers.TickBoxController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.string.number.FloatFieldController;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class TechnicalGUI {
    public final ConfigCategory category;
    private final Config config;

    public TechnicalGUI(Config defaults, Config config) {
        this.config = config;

        SereneSeasonsConfig defaultsSerene = defaults.preset().sereneSeasonsConfig;

        category = ConfigCategory.createBuilder()
                .name(categoryLabel("technical"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("technical"))
                        .options(List.of(
                                createOption(boolean.class, "usePersistentBuffers")
                                        .binding(defaults.preset().usePersistentBuffers, () -> config.selectedCloudPreset().usePersistentBuffers, val -> config.selectedCloudPreset().usePersistentBuffers = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(boolean.class, "useFrustumCulling")
                                        .binding(defaults.preset().useFrustumCulling, () -> config.selectedCloudPreset().useFrustumCulling, val -> config.selectedCloudPreset().useFrustumCulling = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(boolean.class, "useSamplerCaching")
                                        .binding(defaults.preset().useSamplerCaching, () -> config.selectedCloudPreset().useSamplerCaching, val -> config.selectedCloudPreset().useSamplerCaching = val)
                                        .customController(TickBoxController::new)
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("technical.shader"))
                        .options(List.of(
                                LabelOption.create(Component.translatable(LANG_KEY_PREFIX + ".text.shaders")),
                                createOption(boolean.class, "irisSupport")
                                        .binding(defaults.preset().irisSupport, () -> config.selectedCloudPreset().irisSupport, val -> config.selectedCloudPreset().irisSupport = val)
                                        .customController(TickBoxController::new)
                                        .build()
                        ))
                        .build())
                .group(ListOption.<String>createBuilder()
                        .name(groupLabel("compat.dimensions"))
                        .description(OptionDescription.of(groupDescription("compat.dimensions")))
                        // Instant doesn't really work, probably a YACL bug
                        .state(StateManager.createInstant(
                                defaults.preset().enabledDimensions.stream().map(key -> key.identifier().toString()).toList(),
                                () -> config.selectedCloudPreset().enabledDimensions.stream().map(key -> key.identifier().toString()).toList(),
                                this::setValues
                        ))
                        .listener((option, _) -> option.applyValue())
                        .controller(StringControllerBuilder::create)
                        .initial(BuiltinDimensionTypes.OVERWORLD.identifier().toString()).build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("compat.sereneSeasons"))
                        .description(OptionDescription.of(groupDescription("compat.sereneSeasons")))
                        .collapsed(true)
                        .option(LabelOption.create(optionLabel("sereneSeasons.info")))
                        .options(List.of(
                                createOption(float.class, "sereneSeasons.transitionDays", true)
                                        .binding(defaultsSerene.transitionDays, () -> config.selectedCloudPreset().sereneSeasonsConfig.transitionDays, val -> config.selectedCloudPreset().sereneSeasonsConfig.transitionDays = val)
                                        .customController(opt -> new FloatFieldController(opt, 0, Float.MAX_VALUE, ConfigGUI::formatAsDays))
                                        .available(SereneSeasonsCompat.isActive())
                                        .build(),
                                createSereneCloudinessOption(defaultsSerene.earlySpringCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.earlySpringCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.earlySpringCloudiness = val, "sereneSeasons.earlySpringCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midSpringCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.midSpringCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.midSpringCloudiness = val, "sereneSeasons.midSpringCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateSpringCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.lateSpringCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.lateSpringCloudiness = val, "sereneSeasons.lateSpringCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.earlySummerCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.earlySummerCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.earlySummerCloudiness = val, "sereneSeasons.earlySummerCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midSummerCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.midSummerCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.midSummerCloudiness = val, "sereneSeasons.midSummerCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateSummerCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.lateSummerCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.lateSummerCloudiness = val, "sereneSeasons.lateSummerCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.earlyAutumnCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.earlyAutumnCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.earlyAutumnCloudiness = val, "sereneSeasons.earlyAutumnCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midAutumnCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.midAutumnCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.midAutumnCloudiness = val, "sereneSeasons.midAutumnCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateAutumnCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.lateAutumnCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.lateAutumnCloudiness = val, "sereneSeasons.lateAutumnCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.earlyWinterCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.earlyWinterCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.earlyWinterCloudiness = val, "sereneSeasons.earlyWinterCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midWinterCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.midWinterCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.midWinterCloudiness = val, "sereneSeasons.midWinterCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateWinterCloudiness, () -> config.selectedCloudPreset().sereneSeasonsConfig.lateWinterCloudiness, val -> config.selectedCloudPreset().sereneSeasonsConfig.lateWinterCloudiness = val, "sereneSeasons.lateWinterCloudiness")
                        ))
                        .build())
                .build();
    }

    private static Option<Float> createSereneCloudinessOption(float defaultValue, Supplier<Float> getter, Consumer<Float> setter, String key) {
        return createOption(float.class, key, false)
                .binding(defaultValue, getter, setter)
                .customController(opt -> new FloatSliderController(opt, 0, 2, 0.1f, ConfigGUI::formatAsTimes))
                .available(SereneSeasonsCompat.isActive())
                .build();
    }

    private void setValues(List<String> values) {
        this.config.selectedCloudPreset().enabledDimensions = values.stream()
                .map(value -> {
                    if (!value.contains(":")) return null;
                    return Identifier.tryParse(value);
                })
                .filter(Objects::nonNull)
                .distinct()
                .map(value -> ResourceKey.create(Registries.DIMENSION_TYPE, value))
                .toList();
    }
}
