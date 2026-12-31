package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.ActiveConfig;
import com.qendolin.betterclouds.config.ConfigV2;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.gui.controllers.ColorController;
import dev.isxander.yacl3.gui.controllers.TickBoxController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.List;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class AppearanceGUI {
    private static final List<Integer> WORLD_CURVATURE_VALUES = List.of(-11, -13, -14, -15, -16, -18, -23, 0, 23, 18, 16, 15, 14, 13, 11);

    public final ConfigCategory category;

    public AppearanceGUI(ConfigV2 defaults, ConfigV2 config) {
        category = ConfigCategory.createBuilder()
                .name(categoryLabel("appearance"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("appearance.geometry"))
                        .options(List.of(
                                presetOption(float.class, "sizeXZ")
                                        .binding(defaults.firstPreset().sizeXZ, () -> config.selectedCloudPreset().sizeXZ, val -> config.selectedCloudPreset().sizeXZ = val)
                                        .customController(opt -> new FloatSliderController(opt, 2, 64, 1))
                                        .build(),
                                presetOption(float.class, "sizeY")
                                        .binding(defaults.firstPreset().sizeY, () -> config.selectedCloudPreset().sizeY, val -> config.selectedCloudPreset().sizeY = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 32, 1))
                                        .build(),
                                presetOption(float.class, "scaleFalloffMin")
                                        .binding(defaults.firstPreset().scaleFalloffMin, () -> config.selectedCloudPreset().scaleFalloffMin, val -> config.selectedCloudPreset().scaleFalloffMin = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "travelSpeed")
                                        .binding(defaults.firstPreset().travelSpeed, () -> config.selectedCloudPreset().travelSpeed, val -> config.selectedCloudPreset().travelSpeed = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 0.4f, 0.005f, ConfigGUI::formatAsBlocksPerSecond))
                                        .build(),
                                presetOption(float.class, "windEffectFactor")
                                        .binding(defaults.firstPreset().windEffectFactor, () -> config.selectedCloudPreset().windEffectFactor, val -> config.selectedCloudPreset().windEffectFactor = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "windSpeedFactor")
                                        .binding(defaults.firstPreset().windSpeedFactor, () -> config.selectedCloudPreset().windSpeedFactor, val -> config.selectedCloudPreset().windSpeedFactor = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("appearance.color"))
                        .options(List.of(
                                presetOption(float.class, "opacity")
                                        .binding(defaults.firstPreset().opacity, () -> config.selectedCloudPreset().opacity, val -> config.selectedCloudPreset().opacity = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "opacityFalloff")
                                        .binding(defaults.firstPreset().opacityFalloff, () -> config.selectedCloudPreset().opacityFalloff, val -> config.selectedCloudPreset().opacityFalloff = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 3, 0.1f))
                                        .build(),
                                presetOption(boolean.class, "depthTest")
                                        .binding(defaults.firstPreset().depthTest, () -> config.selectedCloudPreset().depthTest, val -> config.selectedCloudPreset().depthTest = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                presetOption(float.class, "colorVariationFactor")
                                        .binding(defaults.firstPreset().colorVariationFactor, () -> config.selectedCloudPreset().colorVariationFactor, val -> config.selectedCloudPreset().colorVariationFactor = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "gamma")
                                        .binding(defaults.firstPreset().gamma, () -> config.selectedCloudPreset().gamma, val -> config.selectedCloudPreset().gamma = val)
                                        .customController(opt -> new FloatSliderController(opt, -5, 5, 0.01f, ConfigGUI::formatAsTwoDecimals))
                                        .build(),
                                presetOption(float.class, "dayBrightness")
                                        .binding(defaults.firstPreset().dayBrightness, () -> config.selectedCloudPreset().dayBrightness, val -> config.selectedCloudPreset().dayBrightness = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.1f, 4, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "nightBrightness")
                                        .binding(defaults.firstPreset().nightBrightness, () -> config.selectedCloudPreset().nightBrightness, val -> config.selectedCloudPreset().nightBrightness = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.1f, 4, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "saturation")
                                        .binding(defaults.firstPreset().saturation, () -> config.selectedCloudPreset().saturation, val -> config.selectedCloudPreset().saturation = val)
                                        .customController(opt -> new FloatSliderController(opt, 0, 2, 0.05f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(Color.class, "topColor")
                                        .binding(new Color(defaults.firstPreset().topColorRed, defaults.firstPreset().topColorGreen, defaults.firstPreset().topColorBlue), () -> new Color(config.selectedCloudPreset().topColorRed, config.selectedCloudPreset().topColorGreen, config.selectedCloudPreset().topColorBlue), val -> {
                                            config.selectedCloudPreset().topColorRed = val.getRed() / 255f;
                                            config.selectedCloudPreset().topColorGreen = val.getGreen() / 255f;
                                            config.selectedCloudPreset().topColorBlue = val.getBlue() / 255f;
                                        })
                                        .customController(ColorController::new)
                                        .build(),
                                presetOption(Color.class, "bottomColor")
                                        .binding(new Color(defaults.firstPreset().bottomColorRed, defaults.firstPreset().bottomColorGreen, defaults.firstPreset().bottomColorBlue), () -> new Color(config.selectedCloudPreset().bottomColorRed, config.selectedCloudPreset().bottomColorGreen, config.selectedCloudPreset().bottomColorBlue), val -> {
                                            config.selectedCloudPreset().bottomColorRed = val.getRed() / 255f;
                                            config.selectedCloudPreset().bottomColorGreen = val.getGreen() / 255f;
                                            config.selectedCloudPreset().bottomColorBlue = val.getBlue() / 255f;
                                        })
                                        .customController(ColorController::new)
                                        .build(),
                                presetOption(float.class, "colorTransitionEnd")
                                        .binding(defaults.firstPreset().colorTransitionEnd, () -> config.selectedCloudPreset().colorTransitionEnd, val -> config.selectedCloudPreset().colorTransitionEnd = val)
                                        .customController(opt -> new FloatSliderController(opt, 0f, 1f, 0.01f, ConfigGUI::formatAsPercent))
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("appearance.sky"))
                        .options(List.of(
                                presetOption(boolean.class, "nearCloudFade")
                                        .binding(defaults.firstPreset().nearCloudFade, () -> config.selectedCloudPreset().nearCloudFade, val -> config.selectedCloudPreset().nearCloudFade = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                presetOption(boolean.class, "celestialBodyHalo")
                                        .binding(defaults.firstPreset().celestialBodyHalo, () -> config.selectedCloudPreset().celestialBodyHalo, val -> config.selectedCloudPreset().celestialBodyHalo = val)
                                        .customController(TickBoxController::new)
                                        .build(),
                                presetOption(float.class, "sunHaloSizeMultiplier")
                                        .binding(defaults.firstPreset().sunHaloSizeMultiplier, () -> config.selectedCloudPreset().sunHaloSizeMultiplier, val -> config.selectedCloudPreset().sunHaloSizeMultiplier = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.05f, 2, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(float.class, "moonHaloSizeMultiplier")
                                        .binding(defaults.firstPreset().moonHaloSizeMultiplier, () -> config.selectedCloudPreset().moonHaloSizeMultiplier, val -> config.selectedCloudPreset().moonHaloSizeMultiplier = val)
                                        .customController(opt -> new FloatSliderController(opt, 0.05f, 2, 0.01f, ConfigGUI::formatAsPercent))
                                        .build(),
                                presetOption(int.class, "worldCurvatureSize")
                                        .binding(
                                                Math.max(WORLD_CURVATURE_VALUES.indexOf(defaults.firstPreset().worldCurvatureSize), 0),
                                                () -> Math.max(WORLD_CURVATURE_VALUES.indexOf(config.selectedCloudPreset().worldCurvatureSize), 0),
                                                val -> config.selectedCloudPreset().worldCurvatureSize = WORLD_CURVATURE_VALUES.get(val))
                                        .customController(opt -> new IntegerSliderController(opt, 0, WORLD_CURVATURE_VALUES.size() - 1, 1,
                                                i -> WORLD_CURVATURE_VALUES.get(i) == 0 ? Component.translatable("options.off") : Component.literal(WORLD_CURVATURE_VALUES.get(i).toString())))
                                        .build()
                        ))
                        .build())
                .build();
    }
}
