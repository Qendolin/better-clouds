package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.gui.ConfigScreen;
import com.qendolin.betterclouds.gui.YACLOptionBuilder;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ConfigGUI {
    public static final String LANG_KEY_PREFIX = BetterCloudsStatic.MODID + ".config";
    private static final Map<String, Identifier> OPTION_IMAGES = Map.ofEntries(
            Map.entry("colorVariationFactor", optionImage("color_variation")),
            Map.entry("fuzziness", optionImage("fuzziness")),
            Map.entry("opacity", optionImage("opacity")),
            Map.entry("opacityExponent", optionImage("opacity_exponent")),
            Map.entry("opacityFactor", optionImage("opacity_factor")),
            Map.entry("randomPlacement", optionImage("random_placement")),
            Map.entry("samplingScale", optionImage("sampling_scale")),
            Map.entry("saturation", optionImage("saturation")),
            Map.entry("depthTest", optionImage("depth_test")),
            Map.entry("celestialBodyHalo", optionImage("halo")),
            Map.entry("dayBrightness", optionImage("day_brightness")),
            Map.entry("nightBrightness", optionImage("night_brightness")),
            Map.entry("scaleFalloffMin", optionImage("scale_falloff")),
            Map.entry("sizeXZ", optionImage("size_xz")),
            Map.entry("sizeY", optionImage("size_y")),
            Map.entry("spacing", optionImage("spacing")),
            Map.entry("sparsity", optionImage("sparsity")),
            Map.entry("windEffectFactor", optionImage("wind_effect")),
            Map.entry("yOffset", optionImage("y_offset")),
            Map.entry("yRange", optionImage("y_range"))
    );

    public static ConfigScreen create(Screen parent) {
        YetAnotherConfigLib yacl = YetAnotherConfigLib.create(ConfigManager.handler(), (defaults, config, builder) -> {
            CommonGUI commonGUI = new CommonGUI(defaults, config);
            AppearanceGUI appearanceGUI = new AppearanceGUI(defaults, config);
            GenerationGUI generationGUI = new GenerationGUI(defaults, config);
            TechnicalGUI technicalGUI = new TechnicalGUI(defaults, config);

            List<Option<?>> presetOptions = new ArrayList<>();
            collectPresetOptions(presetOptions, commonGUI.category, commonGUI.cloudPresetGUI);
            collectPresetOptions(presetOptions, appearanceGUI.category, commonGUI.cloudPresetGUI);
            collectPresetOptions(presetOptions, generationGUI.category, commonGUI.cloudPresetGUI);
            collectPresetOptions(presetOptions, technicalGUI.category, commonGUI.cloudPresetGUI);
            commonGUI.cloudPresetGUI.setPresetOptions(presetOptions);

            return builder
                    .save(() -> {
                        commonGUI.cloudPresetGUI.onSave();
                        config.sortCloudPresets();
                        ConfigManager.handler().save();
                    })
                    .screenInit(screen -> commonGUI.cloudPresetGUI.setConditionVisibilityListener(
                            () -> ((ConfigScreen) screen).repositionOptions()))
                    .title(Component.translatable(LANG_KEY_PREFIX + ".title"))
                    .category(commonGUI.category)
                    .category(appearanceGUI.category)
                    .category(generationGUI.category)
                    .category(technicalGUI.category);
        });
        return new ConfigScreen(yacl, parent);
    }

    private static void collectPresetOptions(List<Option<?>> options, ConfigCategory category, CloudPresetGUI presetGUI) {
        for (OptionGroup group : category.groups()) {
            if (group == presetGUI.conditionalPresets) {
                continue;
            }
            if (group instanceof ListOption<?> listOption) {
                options.add(listOption);
                continue;
            }
            for (Option<?> option : group.options()) {
                if (option instanceof LabelOption || option instanceof ButtonOption) {
                    continue;
                }
                if (option == presetGUI.selectedPreset) {
                    continue;
                }
                if (presetGUI.isGlobalOption(option)) {
                    continue;
                }
                if (option.name().equals(optionLabel("cloudDistance"))) {
                    continue;
                }
                options.add(option);
            }
        }
    }

    static <T> YACLOptionBuilder<T> createOption(Class<T> typeClass, String key) {
        return createOption(typeClass, key, true);
    }

    static <T> YACLOptionBuilder<T> createOption(Class<T> ignoredTypeClass, String key, boolean hasDescription) {
        YACLOptionBuilder<T> builder = YACLOptionBuilder.create(Option.<T>createBuilder())
                .name(optionLabel(key))
                .instant(false)
                .listener((opt, _) -> opt.applyValue());
        if (hasDescription) {
            OptionDescription.Builder description = OptionDescription.createBuilder()
                    .text(optionDescription(key));
            Identifier image = OPTION_IMAGES.get(key);
            if (image != null) description.webpImage(image);
            builder.description(description.build());
        }
        return builder;
    }

    static Component formatAsSeconds(int ticks) {
        return Component.translatable(LANG_KEY_PREFIX + ".unit.seconds", String.format("%.1f", ticks / 20f));
    }

    static Component formatAsBlocksPerSecond(float value) {
        return Component.translatable(LANG_KEY_PREFIX + ".unit.blocks_per_second", String.format("%.1f", value * 20));
    }

    static Component formatAsChunks(int value) {
        return Component.translatable(LANG_KEY_PREFIX + ".unit.chunks", String.format("%d", value));
    }

    static Component formatAsPercent(float value) {
        return Component.translatable(LANG_KEY_PREFIX + ".unit.percent", ((int) (value * 100)));
    }

    static Component formatAsTimes(float value) {
        return Component.translatable(LANG_KEY_PREFIX + ".unit.times", String.format("%.2f", value));
    }

    static Component formatAsDays(float value) {
        return Component.translatable("gui.days", String.format("%.2f", value));
    }

    static Component formatAsDegrees(Float value) {
        return Component.translatable(LANG_KEY_PREFIX + ".unit.degrees", String.format("%.0f", value));
    }

    static Component formatAsTwoDecimals(Float value) {
        return Component.literal(String.format("%,.2f", value).replaceAll("[\u00a0\u202F]", " "));
    }

    static Component categoryLabel(String key) {
        return Component.translatable(LANG_KEY_PREFIX + ".category." + key);
    }

    static Component groupLabel(String key) {
        return Component.translatable(LANG_KEY_PREFIX + ".group." + key);
    }

    static Component optionLabel(String key) {
        return Component.translatable(LANG_KEY_PREFIX + ".entry." + key);
    }

    static Component optionDescription(String key) {
        return Component.translatable(LANG_KEY_PREFIX + ".entry." + key + ".description");
    }

    static Identifier optionImage(String name) {
        return Identifier.fromNamespaceAndPath(BetterCloudsStatic.MODID, "textures/config/options/" + name + ".webp");
    }

    static Component groupDescription(String key) {
        return Component.translatable(LANG_KEY_PREFIX + ".group." + key + ".description");
    }
}
