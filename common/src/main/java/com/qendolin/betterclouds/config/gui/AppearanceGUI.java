package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.Config;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.gui.controllers.ColorController;
import dev.isxander.yacl3.gui.controllers.TickBoxController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.List;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class AppearanceGUI {
    private static final List<Integer> WORLD_CURVATURE_VALUES = List.of(-11, -13, -14, -15, -16, -18, -23, 0, 23, 18, 16, 15, 14, 13, 11);

    public final ConfigCategory category;

    public AppearanceGUI(Config defaults, Config config) {
        category = ConfigCategory.createBuilder()
                .name(categoryLabel("appearance"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("appearance.geometry"))
                        .options(List.of(
                                createOption(float.class, "sizeXZ")
                                        .binding(defaults.preset().sizeXZ, () -> config.preset().sizeXZ, val -> config.preset().sizeXZ = val)
                                        .customController(opt -> new FloatSliderController(opt, 2, 64, 1))
                                        .build(),
                                createOption(float.class, "sizeY")
                                        .binding(defaults.preset().sizeY, () -> config.preset().sizeY, val -> config.preset().sizeY = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 32, 1))
                                        .build(),
                                createOption(float.class, "scaleFalloffMin")
                                        .binding(defaults.preset().scaleFalloffMin, () -> config.preset().scaleFalloffMin, val -> config.preset().scaleFalloffMin = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "travelSpeed")
                                        .binding(defaults.preset().travelSpeed, () -> config.preset().travelSpeed, val -> config.preset().travelSpeed = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 0.4f, 0.005f, ConfigGUI::formatAsBlocksPerSecond))
                                        .build(),
                                createOption(float.class, "windEffectFactor")
                                        .binding(defaults.preset().windEffectFactor, () -> config.preset().windEffectFactor, val -> config.preset().windEffectFactor = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "windSpeedFactor")
                                        .binding(defaults.preset().windSpeedFactor, () -> config.preset().windSpeedFactor, val -> config.preset().windSpeedFactor = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("appearance.color"))
                        .options(List.of(
                                createOption(float.class, "opacity")
                                        .binding(defaults.preset().opacity, () -> config.preset().opacity, val -> config.preset().opacity = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "opacityFalloff")
                                        .binding(defaults.preset().opacityFalloff, () -> config.preset().opacityFalloff, val -> config.preset().opacityFalloff = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 3, 0.1f))
                                        .build(),
                                createOption(boolean.class, "depthTest")
                                        .binding(defaults.preset().depthTest, () -> config.preset().depthTest, val -> config.preset().depthTest = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(float.class, "colorVariationFactor")
                                        .binding(defaults.preset().colorVariationFactor, () -> config.preset().colorVariationFactor, val -> config.preset().colorVariationFactor = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "gamma")
                                        .binding(defaults.preset().gamma, () -> config.preset().gamma, val -> config.preset().gamma = val)
                                        .customController(opt -> new FloatSliderController(opt, -5, 5, 0.01f, ConfigGUI::formatAsTwoDecimals))
                                        .build(),
                                createOption(float.class, "dayBrightness")
                                        .binding(defaults.preset().dayBrightness, () -> config.preset().dayBrightness, val -> config.preset().dayBrightness = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.1f, 4, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "nightBrightness")
                                        .binding(defaults.preset().nightBrightness, () -> config.preset().nightBrightness, val -> config.preset().nightBrightness = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.1f, 4, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "saturation")
                                        .binding(defaults.preset().saturation, () -> config.preset().saturation, val -> config.preset().saturation = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 2, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(Color.class, "topColor")
                                        .binding(new Color(defaults.preset().topColorRed, defaults.preset().topColorGreen, defaults.preset().topColorBlue), () -> new Color(config.preset().topColorRed, config.preset().topColorGreen, config.preset().topColorBlue), val -> {
                                            config.preset().topColorRed = val.getRed() / 255f;
                                            config.preset().topColorGreen = val.getGreen() / 255f;
                                            config.preset().topColorBlue = val.getBlue() / 255f;
                                        })
                                        .customController(ColorController::new)
                                        .build(),
                                createOption(Color.class, "bottomColor")
                                        .binding(new Color(defaults.preset().bottomColorRed, defaults.preset().bottomColorGreen, defaults.preset().bottomColorBlue), () -> new Color(config.preset().bottomColorRed, config.preset().bottomColorGreen, config.preset().bottomColorBlue), val -> {
                                            config.preset().bottomColorRed = val.getRed() / 255f;
                                            config.preset().bottomColorGreen = val.getGreen() / 255f;
                                            config.preset().bottomColorBlue = val.getBlue() / 255f;
                                        })
                                        .customController(ColorController::new)
                                        .build(),
                                createOption(float.class, "colorTransitionEnd")
                                        .binding(defaults.preset().colorTransitionEnd, () -> config.preset().colorTransitionEnd, val -> config.preset().colorTransitionEnd = val)
                                        .customController(opt -> new FloatSliderController(opt, 0f, 1f, 0.01f, ConfigGUI::formatAsPercent))
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("appearance.sky"))
                        .options(List.of(
                                createOption(boolean.class, "nearCloudFade")
                                        .binding(defaults.preset().nearCloudFade, () -> config.preset().nearCloudFade, val -> config.preset().nearCloudFade = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(boolean.class, "celestialBodyHalo")
                                        .binding(defaults.preset().celestialBodyHalo, () -> config.preset().celestialBodyHalo, val -> config.preset().celestialBodyHalo = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                createOption(float.class, "sunHaloSizeMultiplier")
                                        .binding(defaults.preset().sunHaloSizeMultiplier, () -> config.preset().sunHaloSizeMultiplier, val -> config.preset().sunHaloSizeMultiplier = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.05f, 2, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(float.class, "moonHaloSizeMultiplier")
                                        .binding(defaults.preset().moonHaloSizeMultiplier, () -> config.preset().moonHaloSizeMultiplier, val -> config.preset().moonHaloSizeMultiplier = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.05f, 2, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                createOption(int.class, "worldCurvatureSize")
                                        .binding(
                                                Math.max(WORLD_CURVATURE_VALUES.indexOf(defaults.preset().worldCurvatureSize), 0),
                                                () -> Math.max(WORLD_CURVATURE_VALUES.indexOf(config.preset().worldCurvatureSize), 0),
                                                val -> config.preset().worldCurvatureSize = WORLD_CURVATURE_VALUES.get(val))
                                        .customController(opt -> new IntegerSliderController(opt, 0, WORLD_CURVATURE_VALUES.size() - 1, 1,
                                                i -> WORLD_CURVATURE_VALUES.get(i) == 0 ? Component.translatable("options.off") : Component.literal(WORLD_CURVATURE_VALUES.get(i).toString())))
                                        .build()
                        ))
                        .build())
                .build();
    }
}
