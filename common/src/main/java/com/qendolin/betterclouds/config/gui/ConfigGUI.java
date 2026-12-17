package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.*;
import com.qendolin.betterclouds.gui.*;
import com.qendolin.betterclouds.mixin.runtime.SimpleOptionAccessor;
import com.qendolin.betterclouds.util.Tuple;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.gui.controllers.BooleanController;
import dev.isxander.yacl3.gui.controllers.TickBoxController;
import dev.isxander.yacl3.gui.controllers.cycling.EnumController;
import dev.isxander.yacl3.gui.controllers.slider.FloatSliderController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.*;
import java.util.function.Supplier;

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

    public final ShaderPresetGUI shaderPresetGUI;
    public final NoisePresetGUI noisePresetGUI;
    public final DimensionsGUI dimensionsGUI;

    public final Option<Integer> chunkSize;
    public final Option<Integer> distance;
    public final Option<Float> cloudiness;
    public final Option<Float> fuzziness;
    public final Option<Float> spacing;
    public final Option<Float> sparsity;
    public final Option<Float> randomPlacement;
    public final Option<Float> yRange;
    public final Option<Float> yOffset;
    public final Option<Config.TimeSource> timeSource;
    public final Option<Float> bottomSparsity;
    public final Option<Float> samplingScale;
    public final Option<Float> sizeXZ;
    public final Option<Float> sizeY;
    public final Option<Float> scaleFalloffMin;
    public final Option<Float> travelSpeed;
    public final Option<Float> windEffectFactor;
    public final Option<Float> windSpeedFactor;
    public final Option<Float> colorVariationFactor;
    public final Option<Boolean> celestialBodyHalo;
    public final Option<Float> sunHaloSizeMultiplier;
    public final Option<Float> moonHaloSizeMultiplier;
    public final Option<Boolean> nearCloudFade;

    public final Option<Boolean> enabled;
    public final Option<Boolean> depthTest;
    public final Option<Float> fogRangeFactor;
    public final Option<Float> fogDensityFactor;
    public final Option<Float> fogEndFactor;
    public final Option<Boolean> usePersistentBuffers;
    public final Option<Boolean> useFrustumCulling;
    public final Option<Boolean> useSamplerCaching;

    public final List<Tuple<ConfigCategory.Builder, List<Tuple<OptionGroup.Builder, List<Option<?>>>>>> categories = new ArrayList<>();
    public final Map<ConfigCategory.Builder, Tuple<Integer, ListOption<?>>> listOptions = new HashMap<>();

    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> commonCategory = new ArrayList<>();
    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> generationCategory = new ArrayList<>();
    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> appearanceCategory = new ArrayList<>();
    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> performanceCategory = new ArrayList<>();
    public final List<Tuple<OptionGroup.Builder, List<Option<?>>>> compatCategory = new ArrayList<>();

    public final List<Option<?>> commonGenerationGroup = new ArrayList<>();
    public final List<Option<?>> commonAppearanceGroup = new ArrayList<>();
    public final List<Option<?>> generationVisualGroup = new ArrayList<>();
    public final List<Option<?>> generationPerformanceGroup = new ArrayList<>();
    public final List<Option<?>> appearanceGeometryGroup = new ArrayList<>();
    public final List<Option<?>> appearanceVisibilityGroup = new ArrayList<>();
    public final List<Option<?>> appearanceColorGroup = new ArrayList<>();
    public final List<Option<?>> appearanceSkyGroup = new ArrayList<>();
    public final List<Option<?>> performanceGenerationGroup = new ArrayList<>();
    public final List<Option<?>> performanceTechnicalGroup = new ArrayList<>();

    public ConfigGUI(Config defaults, Config config) {
        shaderPresetGUI = new ShaderPresetGUI(defaults, config);
        noisePresetGUI = new NoisePresetGUI(defaults, config);
        dimensionsGUI = new DimensionsGUI(defaults, config);

        this.chunkSize = createOption(int.class, "chunkSize")
                .binding(defaults.preset().chunkSize, () -> config.preset().chunkSize, val -> config.preset().chunkSize = val)
                .customController(opt -> new IntegerSliderController(opt, 16, 128, 8))
                .build();
        final Supplier<Options> options = () -> Minecraft.getInstance().options;
        int defaultDistance = ((SimpleOptionAccessor) (Object) options.get().cloudRange()).getInitialValue();
        this.distance = createOption(int.class, "cloudDistance")
                .instant(true)
                .binding(defaultDistance,
                        () -> options.get().cloudRange().get(), val -> options.get().cloudRange().set(val))
                .customController(opt -> new IntegerSliderController(opt, 1, Math.max(defaultDistance, 128), 1, ConfigGUI::formatAsChunks))
                .build();
        this.cloudiness = createOption(float.class, "cloudiness")
                .binding(defaults.preset().cloudiness, () -> config.preset().cloudiness, val -> config.preset().cloudiness = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.fuzziness = createOption(float.class, "fuzziness")
                .binding(defaults.preset().fuzziness, () -> config.preset().fuzziness, val -> config.preset().fuzziness = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.spacing = createOption(float.class, "spacing")
                .binding(defaults.preset().spacing, () -> config.preset().spacing, val -> config.preset().spacing = val)
                .customController(opt -> new FloatSliderController(opt, 2, 64, 0.25f))
                .build();
        this.sparsity = createOption(float.class, "sparsity")
                .binding(defaults.preset().sparsity, () -> config.preset().sparsity, val -> config.preset().sparsity = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.randomPlacement = createOption(float.class, "randomPlacement")
                .binding(defaults.preset().randomPlacement, () -> config.preset().randomPlacement, val -> config.preset().randomPlacement = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.yRange = createOption(float.class, "yRange")
                .binding(defaults.preset().yRange, () -> config.preset().yRange, val -> config.preset().yRange = val)
                .customController(opt -> new FloatSliderController(opt, 0, 265, 1))
                .build();
        this.yOffset = createOption(float.class, "yOffset")
                .binding(defaults.preset().yOffset, () -> config.preset().yOffset, val -> config.preset().yOffset = val)
                .customController(opt -> new FloatSliderController(opt, -384, 256, 8))
                .build();
        this.timeSource = createOption(Config.TimeSource.class, "timeSource")
                .binding(defaults.preset().timeSource, () -> config.preset().timeSource, val -> config.preset().timeSource = val)
                .customController(opt -> new EnumController<>(opt, Config.TimeSource.class))
                .build();
        this.bottomSparsity = createOption(float.class, "bottomSparsity")
                .binding(defaults.preset().bottomSparsity, () -> config.preset().bottomSparsity, val -> config.preset().bottomSparsity = val)
                .customController(opt -> new FloatSliderController(opt, 0f, 1f, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.samplingScale = createOption(float.class, "samplingScale")
                .binding(defaults.preset().samplingScale, () -> config.preset().samplingScale, val -> config.preset().samplingScale = val)
                .customController(opt -> new FloatSliderController(opt, 0.25f, 4, 0.01f, ConfigGUI::formatAsTimes))
                .build();
        this.sizeXZ = createOption(float.class, "sizeXZ")
                .binding(defaults.preset().sizeXZ, () -> config.preset().sizeXZ, val -> config.preset().sizeXZ = val)
                .customController(opt -> new FloatSliderController(opt, 2, 64, 1))
                .build();
        this.sizeY = createOption(float.class, "sizeY")
                .binding(defaults.preset().sizeY, () -> config.preset().sizeY, val -> config.preset().sizeY = val)
                .customController(opt -> new FloatSliderController(opt, 0, 32, 1))
                .build();
        this.scaleFalloffMin = createOption(float.class, "scaleFalloffMin")
                .binding(defaults.preset().scaleFalloffMin, () -> config.preset().scaleFalloffMin, val -> config.preset().scaleFalloffMin = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                .build();
        this.travelSpeed = createOption(float.class, "travelSpeed")
                .binding(defaults.preset().travelSpeed, () -> config.preset().travelSpeed, val -> config.preset().travelSpeed = val)
                .customController(opt -> new FloatSliderController(opt, 0, 0.4f, 0.005f, ConfigGUI::formatAsBlocksPerSecond))
                .build();
        this.windEffectFactor = createOption(float.class, "windEffectFactor")
                .binding(defaults.preset().windEffectFactor, () -> config.preset().windEffectFactor, val -> config.preset().windEffectFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                .build();
        this.windSpeedFactor = createOption(float.class, "windSpeedFactor")
                .binding(defaults.preset().windSpeedFactor, () -> config.preset().windSpeedFactor, val -> config.preset().windSpeedFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                .build();
        this.colorVariationFactor = createOption(float.class, "colorVariationFactor")
                .binding(defaults.preset().colorVariationFactor, () -> config.preset().colorVariationFactor, val -> config.preset().colorVariationFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0, 1, 0.05f, ConfigGUI::formatAsPercent))
                .build();
        this.celestialBodyHalo = createOption(boolean.class, "celestialBodyHalo")
                .binding(defaults.preset().celestialBodyHalo, () -> config.preset().celestialBodyHalo, val -> config.preset().celestialBodyHalo = val)
                .customController(TickBoxController::new)
                .build();
        this.sunHaloSizeMultiplier = createOption(float.class, "sunHaloSizeMultiplier")
                .binding(defaults.preset().sunHaloSizeMultiplier, () -> config.preset().sunHaloSizeMultiplier, val -> config.preset().sunHaloSizeMultiplier = val)
                .customController(opt -> new FloatSliderController(opt, 0.05f, 2, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.moonHaloSizeMultiplier = createOption(float.class, "moonHaloSizeMultiplier")
                .binding(defaults.preset().moonHaloSizeMultiplier, () -> config.preset().moonHaloSizeMultiplier, val -> config.preset().moonHaloSizeMultiplier = val)
                .customController(opt -> new FloatSliderController(opt, 0.05f, 2, 0.01f, ConfigGUI::formatAsPercent))
                .build();
        this.nearCloudFade = createOption(boolean.class, "nearCloudFade")
                .binding(defaults.preset().nearCloudFade, () -> config.preset().nearCloudFade, val -> config.preset().nearCloudFade = val)
                .customController(TickBoxController::new)
                .build();
        this.enabled = createOption(boolean.class, "enabled")
                .binding(defaults.preset().enabled, () -> config.preset().enabled, val -> config.preset().enabled = val)
                .customController(opt -> new BooleanController(opt, val -> Component.translatable(LANG_KEY_PREFIX + ".entry.enabled." + val), false))
                .build();
        this.depthTest = createOption(boolean.class, "depthTest")
                .binding(defaults.preset().depthTest, () -> config.preset().depthTest, val -> config.preset().depthTest = val)
                .customController(TickBoxController::new)
                .build();
        this.fogRangeFactor = createOption(float.class, "fogRangeFactor")
                .binding(defaults.preset().fogRangeFactor, () -> config.preset().fogRangeFactor, val -> config.preset().fogRangeFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0.1f, 8.0f, 0.1f, ConfigGUI::formatAsTimes))
                .build();
        this.fogDensityFactor = createOption(float.class, "fogDensityFactor")
                .binding(defaults.preset().fogDensityFactor, () -> config.preset().fogDensityFactor, val -> config.preset().fogDensityFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0.1f, 8.0f, 0.1f, ConfigGUI::formatAsTimes))
                .build();
        this.fogEndFactor = createOption(float.class, "fogEndFactor")
                .binding(defaults.preset().fogEndFactor, () -> config.preset().fogEndFactor, val -> config.preset().fogEndFactor = val)
                .customController(opt -> new FloatSliderController(opt, 0.1f, 8.0f, 0.1f, ConfigGUI::formatAsTimes))
                .build();
        this.usePersistentBuffers = createOption(boolean.class, "usePersistentBuffers")
                .binding(defaults.preset().usePersistentBuffers, () -> config.preset().usePersistentBuffers, val -> config.preset().usePersistentBuffers = val)
                .customController(TickBoxController::new)
                .build();
        this.useFrustumCulling = createOption(boolean.class, "useFrustumCulling")
                .binding(defaults.preset().useFrustumCulling, () -> config.preset().useFrustumCulling, val -> config.preset().useFrustumCulling = val)
                .customController(TickBoxController::new)
                .build();
        this.useSamplerCaching = createOption(boolean.class, "useSamplerCaching")
                .binding(defaults.preset().useSamplerCaching, () -> config.preset().useSamplerCaching, val -> config.preset().useSamplerCaching = val)
                .customController(TickBoxController::new)
                .build();

        categories.add(new Tuple<>(ConfigCategory.createBuilder()
                .name(categoryLabel("common")), commonCategory));

        commonCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("common.appearance")), commonAppearanceGroup));
        commonAppearanceGroup.addAll(List.of(
                enabled,
                shaderPresetGUI.opacity,
                shaderPresetGUI.opacityFactor
        ));

        commonCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("common.generation")), commonGenerationGroup));
        commonGenerationGroup.addAll(List.of(
                sizeXZ,
                sizeY,
                spacing,
                samplingScale,
                distance
        ));

        commonCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("common.shaders")), shaderPresetGUI.commonShadersGroup));

        categories.add(new Tuple<>(ConfigCategory.createBuilder()
                .name(categoryLabel("generation")), generationCategory));

        generationCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("generation.visual")), generationVisualGroup));
        generationVisualGroup.addAll(List.of(
                randomPlacement,
                fuzziness,
                sparsity,
                cloudiness,
                yRange,
                yOffset,
                timeSource,
                bottomSparsity,
                spacing,
                samplingScale
        ));

        generationCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("generation.performance")), generationPerformanceGroup));
        generationPerformanceGroup.addAll(List.of(
                distance,
                chunkSize
        ));

        categories.add(new Tuple<>(ConfigCategory.createBuilder()
                .name(categoryLabel("appearance")), appearanceCategory));

        appearanceCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("appearance.geometry")), appearanceGeometryGroup));
        appearanceGeometryGroup.addAll(List.of(
                sizeXZ,
                sizeY,
                scaleFalloffMin,
                travelSpeed,
                windEffectFactor,
                windSpeedFactor
        ));

        appearanceCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("appearance.visibility")), appearanceVisibilityGroup));
        appearanceVisibilityGroup.addAll(List.of(
                enabled,
                shaderPresetGUI.opacity,
                shaderPresetGUI.opacityFactor,
                shaderPresetGUI.opacityExponent,
                depthTest,
                fogRangeFactor,
                fogDensityFactor,
                fogEndFactor
        ));

        appearanceCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("appearance.color")), appearanceColorGroup));
        appearanceColorGroup.addAll(List.of(
                colorVariationFactor,
                shaderPresetGUI.gamma,
                shaderPresetGUI.dayBrightness,
                shaderPresetGUI.nightBrightness,
                shaderPresetGUI.saturation,
                shaderPresetGUI.topColor,
                shaderPresetGUI.bottomColor,
                shaderPresetGUI.colorTransitionEnd
        ));

        appearanceCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("appearance.sky")), appearanceSkyGroup));
        appearanceSkyGroup.addAll(List.of(
                nearCloudFade,
                celestialBodyHalo,
                sunHaloSizeMultiplier,
                moonHaloSizeMultiplier
        ));

        categories.add(new Tuple<>(ConfigCategory.createBuilder()
                .name(categoryLabel("performance")), performanceCategory));

        performanceCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("performance.generation")), performanceGenerationGroup));
        performanceGenerationGroup.addAll(List.of(
                spacing,
                chunkSize,
                distance,
                sparsity,
                fuzziness
        ));

        performanceCategory.add(new Tuple<>(OptionGroup.createBuilder()
                .name(groupLabel("performance.technical")), performanceTechnicalGroup));
        performanceTechnicalGroup.addAll(List.of(usePersistentBuffers, useFrustumCulling, useSamplerCaching));

        categories.add(new Tuple<>(ConfigCategory.createBuilder()
                .name(categoryLabel("shaders")), shaderPresetGUI.shadersCategory));

        ConfigCategory.Builder builder = ConfigCategory.createBuilder().name(categoryLabel("noise"));
        categories.add(new Tuple<>(builder, noisePresetGUI.noiseCategory));

        listOptions.put(builder, new Tuple<>(0, noisePresetGUI.noiseBuilder));

        categories.add(new Tuple<>(ConfigCategory.createBuilder()
                .name(categoryLabel("compat")), compatCategory));

        compatCategory.add(new Tuple<>(new OptionGroupBuilderWrapper(dimensionsGUI.compatDimensionsListGroup),
                List.of()));
    }

    public static ConfigScreen create(Screen parent) {
        YetAnotherConfigLib yacl = YetAnotherConfigLib.create(ConfigManager.handler(),
                (defaults, config, builder) -> new ConfigGUI(defaults, config).assemble(builder));
        return new ConfigScreen(yacl, parent);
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

    public YetAnotherConfigLib.Builder assemble(YetAnotherConfigLib.Builder builder) {
        builder.save(() -> ConfigManager.handler().save())
                .title(Component.translatable(LANG_KEY_PREFIX + ".title"));

        for (Tuple<ConfigCategory.Builder, List<Tuple<OptionGroup.Builder, List<Option<?>>>>> categoryPair : categories) {
            ConfigCategory.Builder categoryBuilder = categoryPair.getA();
            int listInsertInd = listOptions.containsKey(categoryBuilder) ? listOptions.get(categoryBuilder).getA() : -1;

            int i = 0;
            for (Tuple<OptionGroup.Builder, List<Option<?>>> groupPair : categoryPair.getB()) {
                if (i++ == listInsertInd) {
                    categoryBuilder.group(listOptions.get(categoryBuilder).getB());
                    i++;
                }
                OptionGroup.Builder groupBuilder = groupPair.getA();
                if (!groupPair.getB().isEmpty())
                    groupBuilder.options(groupPair.getB());
                categoryBuilder.group(groupBuilder.build());
            }
            builder.category(categoryBuilder.build());
        }

        return builder;
    }
}
