package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.preset.old.ShaderPresetConfig;
import com.qendolin.betterclouds.gui.*;
import com.qendolin.betterclouds.util.Tuple;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.gui.controllers.ColorController;
import dev.isxander.yacl3.gui.controllers.TickBoxController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class ShaderPresetGUI {

    public final Option<Float> opacity;
    public final Option<Float> opacityFactor;
    public final Option<Float> opacityExponent;
    public final Option<Float> sunPathAngle;
    public final Option<Float> upscaleResolutionFactor;
    public final List<Integer> worldCurvatureValues = List.of(-11, -13, -14, -15, -16, -18, -23, 0, 23, 18, 16, 15, 14, 13, 11);
    public final Option<Integer> worldCurvatureSize; // option value is the index
    public final Option<Float> saturation;
    public final Option<Color> topColor;
    public final Option<Color> bottomColor;
    public final Option<Float> colorTransitionEnd;
    public final Option<Float> gamma;
    public final Option<Float> dayBrightness;
    public final Option<Float> nightBrightness;
    public final Option<Integer> sunriseStartTime;
    public final Option<Integer> sunriseEndTime;
    public final Option<Integer> sunsetStartTime;
    public final Option<Integer> sunsetEndTime;
    public final LabelOption irisDisclaimer;
    public final Option<Boolean> irisSupport;
    public final Option<Boolean> cloudOverride;
    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> shadersCategory = new ArrayList<>();
    public final List<Option<?>> commonShadersGroup = new ArrayList<>();
    public final List<Option<?>> shadersGeneralGroup = new ArrayList<>();
    public final List<Option<?>> shadersPresetGroup = new ArrayList<>();
    public final List<Option<?>> shadersColorGroup = new ArrayList<>();
    public final List<Option<?>> shadersMiscGroup = new ArrayList<>();
    public final List<Option<?>> shadersTechnicalGroup = new ArrayList<>();
    private final List<Option<?>> shaderConfigPresetOptions = new ArrayList<>();

    private final List<ShaderPresetConfig> presetsToBeDeleted = new ArrayList<>();

    public ShaderPresetGUI(Config defaults, Config config) {
        this.saturation = createOption(float.class, "saturation")
                .binding(defaults.preset().saturation, () -> config.preset().saturation, val -> config.preset().saturation = val)
                .customController(opt -> new FloatSliderController(opt, 0, 2, 0.05f, ConfigGUI::formatAsPercent))
                .build();
        this.topColor = createOption(Color.class, "topColor")
                .binding(new Color(defaults.preset().topColorRed, defaults.preset().topColorGreen, defaults.preset().topColorBlue), () -> new Color(config.preset().topColorRed, config.preset().topColorGreen, config.preset().topColorBlue), val -> {
                    config.preset().topColorRed = val.getRed() / 255f;
                    config.preset().topColorGreen = val.getGreen() / 255f;
                    config.preset().topColorBlue = val.getBlue() / 255f;
                })
                .customController(ColorController::new)
                .build();
        this.bottomColor = createOption(Color.class, "bottomColor")
                .binding(new Color(defaults.preset().bottomColorRed, defaults.preset().bottomColorGreen, defaults.preset().bottomColorBlue), () -> new Color(config.preset().bottomColorRed, config.preset().bottomColorGreen, config.preset().bottomColorBlue), val -> {
                    config.preset().bottomColorRed = val.getRed() / 255f;
                    config.preset().bottomColorGreen = val.getGreen() / 255f;
                    config.preset().bottomColorBlue = val.getBlue() / 255f;
                })
                .customController(ColorController::new)
                .build();
        this.colorTransitionEnd = createOption(float.class, "colorTransitionEnd")
                .binding(defaults.preset().colorTransitionEnd, () -> config.preset().colorTransitionEnd, val -> config.preset().colorTransitionEnd = val)
                .customController(opt -> new FloatSliderController(opt, 0f, 1f, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.gamma = createOption(float.class, "gamma")
                .binding(defaults.preset().gamma, () -> config.preset().gamma, val -> config.preset().gamma = val)
                .customController(opt -> new FloatSliderController(opt, -5, 5, 0.01f, ConfigGUI::formatAsTwoDecimals))
                .build();
        this.dayBrightness = createOption(float.class, "dayBrightness")
                .binding(defaults.preset().dayBrightness, () -> config.preset().dayBrightness, val -> config.preset().dayBrightness = val)
                .customController(opt -> new FloatSliderController(opt, 0.1f, 4, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.nightBrightness = createOption(float.class, "nightBrightness")
                .binding(defaults.preset().nightBrightness, () -> config.preset().nightBrightness, val -> config.preset().nightBrightness = val)
                .customController(opt -> new FloatSliderController(opt, 0.1f, 4, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.sunriseStartTime = createOption(int.class, "sunriseStartTime")
                .binding(defaults.preset().sunriseStartTime, () -> config.preset().sunriseStartTime, val -> config.preset().sunriseStartTime = val)
                .customController(opt -> new CustomIntegerFieldController(opt, -6000, 6000))
                .build();
        this.sunriseEndTime = createOption(int.class, "sunriseEndTime")
                .binding(defaults.preset().sunriseEndTime, () -> config.preset().sunriseEndTime, val -> config.preset().sunriseEndTime = val)
                .customController(opt -> new CustomIntegerFieldController(opt, -6000, 6000))
                .build();
        this.sunsetStartTime = createOption(int.class, "sunsetStartTime")
                .binding(defaults.preset().sunsetStartTime, () -> config.preset().sunsetStartTime, val -> config.preset().sunsetStartTime = val)
                .customController(opt -> new CustomIntegerFieldController(opt, 6000, 18000))
                .build();
        this.sunsetEndTime = createOption(int.class, "sunsetEndTime")
                .binding(defaults.preset().sunsetEndTime, () -> config.preset().sunsetEndTime, val -> config.preset().sunsetEndTime = val)
                .customController(opt -> new CustomIntegerFieldController(opt, 6000, 18000))
                .build();
        this.upscaleResolutionFactor = createOption(float.class, "upscaleResolutionFactor")
                .binding(defaults.preset().upscaleResolutionFactor, () -> config.preset().upscaleResolutionFactor, val -> config.preset().upscaleResolutionFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0.25f, 1.0f, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.sunPathAngle = createOption(float.class, "sunPathAngle")
                .binding(defaults.preset().sunPathAngle, () -> config.preset().sunPathAngle, val -> config.preset().sunPathAngle = val)
                .customController(opt -> new FloatSliderController(opt, -60f, 60f, 1f, ConfigGUI::formatAsDegrees))
                .build();
        this.opacityFactor = createOption(float.class, "opacityFactor")
                .binding(defaults.preset().opacityFactor, () -> config.preset().opacityFactor, val -> config.preset().opacityFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.opacityExponent = createOption(float.class, "opacityExponent")
                .binding(defaults.preset().opacityExponent, () -> config.preset().opacityExponent, val -> config.preset().opacityExponent = val)
                .customController(opt -> new FloatSliderController(opt, 0.25f, 4f, 0.01f, ConfigGUI::formatAsTwoDecimals))
                .build();
        this.opacity = createOption(float.class, "opacity")
                .binding(defaults.preset().opacity, () -> config.preset().opacity, val -> config.preset().opacity = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.worldCurvatureSize = createOption(int.class, "worldCurvatureSize")
                .binding(
                        Math.max(worldCurvatureValues.indexOf(defaults.preset().worldCurvatureSize), 0),
                        () -> Math.max(worldCurvatureValues.indexOf(config.preset().worldCurvatureSize), 0),
                        val -> config.preset().worldCurvatureSize = worldCurvatureValues.get(val))
                .customController(opt -> new IntegerSliderController(opt, 0, worldCurvatureValues.size() - 1, 1,
                        i -> worldCurvatureValues.get(i) == 0 ? Component.translatable("options.off") : Component.literal(worldCurvatureValues.get(i).toString())))
                .build();
        shaderConfigPresetOptions.addAll(List.of(
                saturation,
                topColor,
                bottomColor,
                colorTransitionEnd,
                gamma,
                dayBrightness,
                nightBrightness,
                sunriseStartTime,
                sunriseEndTime,
                sunsetStartTime,
                sunsetEndTime,
                upscaleResolutionFactor,
                sunPathAngle,
                opacityFactor,
                opacityExponent,
                opacity,
                worldCurvatureSize));

        this.irisDisclaimer = LabelOption.create(Component.translatable(LANG_KEY_PREFIX + ".text.shaders"));
        this.irisSupport = createOption(boolean.class, "irisSupport")
                .binding(defaults.preset().irisSupport, () -> config.preset().irisSupport, val -> config.preset().irisSupport = val)
                .customController(TickBoxController::new)
                .build();
        this.cloudOverride = createOption(boolean.class, "cloudOverride")
                .binding(defaults.preset().cloudOverride, () -> config.preset().cloudOverride, val -> config.preset().cloudOverride = val)
                .customController(TickBoxController::new)
                .build();


        commonShadersGroup.addAll(List.of(
                irisDisclaimer,
                irisSupport,
                gamma,
                dayBrightness,
                nightBrightness,
                sunPathAngle
        ));

        shadersCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("shaders.general")), shadersGeneralGroup));
        shadersGeneralGroup.addAll(List.of(
                irisDisclaimer,
                irisSupport,
                cloudOverride
        ));

        shadersCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("shaders.presets")), shadersPresetGroup));

        shadersCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("shaders.color")), shadersColorGroup));
        shadersColorGroup.addAll(List.of(
                gamma,
                dayBrightness,
                nightBrightness,
                saturation,
                topColor,
                bottomColor,
                colorTransitionEnd
        ));

        shadersCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("shaders.misc")), shadersMiscGroup));
        shadersMiscGroup.add(worldCurvatureSize);

        shadersCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("shaders.technical")), shadersTechnicalGroup));
        shadersTechnicalGroup.addAll(List.of(
                sunPathAngle,
                sunriseStartTime,
                sunriseEndTime,
                sunsetStartTime,
                sunsetEndTime,
                upscaleResolutionFactor
        ));
    }
}
