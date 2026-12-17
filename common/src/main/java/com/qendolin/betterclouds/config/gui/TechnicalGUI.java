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
    private List<String> values;

    public TechnicalGUI(Config defaults, Config config) {
        this.config = config;
        values = config.preset().enabledDimensions.stream().map(key -> key.identifier().toString()).toList();

        SereneSeasonsConfig defaultsSerene = defaults.preset().sereneSeasonsConfig;
        SereneSeasonsConfig configSerene = config.preset().sereneSeasonsConfig;

        category = ConfigCategory.createBuilder()
                .name(categoryLabel("technical"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("technical"))
                        .options(List.of(
                                createOption(boolean.class, "usePersistentBuffers")
                                        .binding(defaults.preset().usePersistentBuffers, () -> config.preset().usePersistentBuffers, val -> config.preset().usePersistentBuffers = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(boolean.class, "useFrustumCulling")
                                        .binding(defaults.preset().useFrustumCulling, () -> config.preset().useFrustumCulling, val -> config.preset().useFrustumCulling = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(boolean.class, "useSamplerCaching")
                                        .binding(defaults.preset().useSamplerCaching, () -> config.preset().useSamplerCaching, val -> config.preset().useSamplerCaching = val)
                                        .customController(TickBoxController::new)
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("technical.shader"))
                        .options(List.of(
                                LabelOption.create(Component.translatable(LANG_KEY_PREFIX + ".text.shaders")),
                                createOption(boolean.class, "irisSupport")
                                        .binding(defaults.preset().irisSupport, () -> config.preset().irisSupport, val -> config.preset().irisSupport = val)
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
                                () -> values,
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
                                        .binding(defaultsSerene.transitionDays, () -> configSerene.transitionDays, val -> configSerene.transitionDays = val)
                                        .customController(opt -> new FloatFieldController(opt, 0, Float.MAX_VALUE, ConfigGUI::formatAsDays))
                                        .available(SereneSeasonsCompat.isActive())
                                        .build(),
                                createSereneCloudinessOption(defaultsSerene.earlySpringCloudiness, () -> configSerene.earlySpringCloudiness, val -> configSerene.earlySpringCloudiness = val, "sereneSeasons.earlySpringCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midSpringCloudiness, () -> configSerene.midSpringCloudiness, val -> configSerene.midSpringCloudiness = val, "sereneSeasons.midSpringCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateSpringCloudiness, () -> configSerene.lateSpringCloudiness, val -> configSerene.lateSpringCloudiness = val, "sereneSeasons.lateSpringCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.earlySummerCloudiness, () -> configSerene.earlySummerCloudiness, val -> configSerene.earlySummerCloudiness = val, "sereneSeasons.earlySummerCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midSummerCloudiness, () -> configSerene.midSummerCloudiness, val -> configSerene.midSummerCloudiness = val, "sereneSeasons.midSummerCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateSummerCloudiness, () -> configSerene.lateSummerCloudiness, val -> configSerene.lateSummerCloudiness = val, "sereneSeasons.lateSummerCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.earlyAutumnCloudiness, () -> configSerene.earlyAutumnCloudiness, val -> configSerene.earlyAutumnCloudiness = val, "sereneSeasons.earlyAutumnCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midAutumnCloudiness, () -> configSerene.midAutumnCloudiness, val -> configSerene.midAutumnCloudiness = val, "sereneSeasons.midAutumnCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateAutumnCloudiness, () -> configSerene.lateAutumnCloudiness, val -> configSerene.lateAutumnCloudiness = val, "sereneSeasons.lateAutumnCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.earlyWinterCloudiness, () -> configSerene.earlyWinterCloudiness, val -> configSerene.earlyWinterCloudiness = val, "sereneSeasons.earlyWinterCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.midWinterCloudiness, () -> configSerene.midWinterCloudiness, val -> configSerene.midWinterCloudiness = val, "sereneSeasons.midWinterCloudiness"),
                                createSereneCloudinessOption(defaultsSerene.lateWinterCloudiness, () -> configSerene.lateWinterCloudiness, val -> configSerene.lateWinterCloudiness = val, "sereneSeasons.lateWinterCloudiness")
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
        this.values = values;
        this.config.preset().enabledDimensions = values.stream()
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
