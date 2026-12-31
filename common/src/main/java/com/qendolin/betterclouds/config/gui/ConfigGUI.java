package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.ConfigV2;
import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.config.condition.AlwaysCondition;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.CloudPresetSerializer;
import com.qendolin.betterclouds.gui.ConfigScreen;
import com.qendolin.betterclouds.gui.YACLOptionBuilder;
import com.qendolin.betterclouds.mixin.duck.OptionDuck;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.ControllerBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.function.*;

public class ConfigGUI {
    public static final String LANG_KEY_PREFIX = BetterCloudsStatic.MODID + ".config";
    static final List<Option<?>> PRESET_OPTIONS = new ObjectArrayList<>();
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
            PRESET_OPTIONS.clear();
            defaults.loadDefaultPresets();
            CommonGUI commonGUI = new CommonGUI(defaults, config);
            AppearanceGUI appearanceGUI = new AppearanceGUI(defaults, config);
            GenerationGUI generationGUI = new GenerationGUI(defaults, config);
            TechnicalGUI technicalGUI = new TechnicalGUI(defaults, config);
            commonGUI.syncPresetOptions();

            return builder
                    .save(() -> {
                        commonGUI.onSave();
                        ConfigManager.handler().save();
                    })
                    .screenInit(screen -> commonGUI.setConditionVisibilityListener(
                            () -> ((ConfigScreen) screen).repositionOptions()))
                    .title(Component.translatable(LANG_KEY_PREFIX + ".title"))
                    .category(commonGUI.category)
                    .category(appearanceGUI.category)
                    .category(generationGUI.category)
                    .category(technicalGUI.category);
        });
        return new ConfigScreen(yacl, parent);
    }

    static <T> YACLOptionBuilder<T> presetOption(Class<T> typeClass, String key) {
        return presetOption(typeClass, key, true);
    }

    static <T> YACLOptionBuilder<T> presetOption(Class<T> typeClass, String key, boolean hasDescription) {
        YACLOptionBuilder<T> builder = createOption(typeClass, key, hasDescription);
        if (!"presetTitle".equals(key)) {
            builder.decorateBinding(ConfigGUI::wrapPresetBinding);
        }
        return builder.onBuild(option -> {
            PRESET_OPTIONS.add(option);
            ((OptionDuck) option).betterclouds$setColorSupplier(() -> presetOptionColor(option));
        });
    }

    private static <T> Binding<T> wrapPresetBinding(Binding<T> delegate) {
        return new Binding<>() {
            @Override
            public void setValue(T value) {
                ConfigV2 config = ConfigManager.instance();
                T previous = delegate.getValue();
                delegate.setValue(value);
                config.propagateDefaultPresetChange(delegate, previous, value);
            }

            @Override
            public T getValue() {
                return delegate.getValue();
            }

            @Override
            public T defaultValue() {
                return delegate.defaultValue();
            }
        };
    }

    private static <T> ChatFormatting presetOptionColor(Option<T> option) {
        ConfigV2 config = ConfigManager.instance();
        CloudPreset selected = config.selectedCloudPreset();
        CloudPreset defaults = CloudPresetSerializer.defaultsFor(config, selected);
        if (defaults == null) return null;
        T value = config.withPreset(selected, () -> option.binding().getValue());
        T defaultValue = config.withPreset(defaults, () -> option.binding().getValue());
        return Objects.equals(value, defaultValue) ?
                (config.selectedCondition() instanceof AlwaysCondition) ? null : ChatFormatting.GRAY
                : ChatFormatting.YELLOW;
    }

    static <T> ListOption.Builder<T> presetListOption(String key) {
        return new PresetListOptionBuilder<>(ListOption.<T>createBuilder()
                .name(groupLabel(key))
                .description(OptionDescription.of(groupDescription(key))));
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

    private record PresetListOptionBuilder<T>(ListOption.Builder<T> delegate) implements ListOption.Builder<T> {

        @Override
        public ListOption.Builder<T> name(@NonNull Component name) {
            delegate.name(name);
            return this;
        }

        @Override
        public ListOption.Builder<T> description(@NonNull OptionDescription description) {
            delegate.description(description);
            return this;
        }

        @Override
        public ListOption.Builder<T> initial(@NonNull Supplier<T> initial) {
            delegate.initial(initial);
            return this;
        }

        @Override
        public ListOption.Builder<T> initial(@NonNull T initial) {
            delegate.initial(initial);
            return this;
        }

        @Override
        public ListOption.Builder<T> controller(@NonNull Function<Option<T>, ControllerBuilder<T>> controller) {
            delegate.controller(controller);
            return this;
        }

        @Override
        public ListOption.Builder<T> customController(@NonNull Function<ListOptionEntry<T>, Controller<T>> control) {
            delegate.customController(control);
            return this;
        }

        @Override
        public ListOption.Builder<T> state(@NonNull StateManager<List<T>> stateManager) {
            delegate.state(stateManager);
            return this;
        }

        @Override
        public ListOption.Builder<T> binding(@NonNull Binding<List<T>> binding) {
            delegate.binding(wrapPresetBinding(binding));
            return this;
        }

        @Override
        public ListOption.Builder<T> binding(@NonNull List<T> def, @NonNull Supplier<List<T>> getter, @NonNull Consumer<List<T>> setter) {
            delegate.binding(wrapPresetBinding(Binding.generic(def, getter, setter)));
            return this;
        }

        @Override
        public ListOption.Builder<T> available(boolean available) {
            delegate.available(available);
            return this;
        }

        @Override
        public ListOption.Builder<T> minimumNumberOfEntries(int minimum) {
            delegate.minimumNumberOfEntries(minimum);
            return this;
        }

        @Override
        public ListOption.Builder<T> maximumNumberOfEntries(int maximum) {
            delegate.maximumNumberOfEntries(maximum);
            return this;
        }

        @Override
        public ListOption.Builder<T> insertEntriesAtEnd(boolean insertEntriesAtEnd) {
            delegate.insertEntriesAtEnd(insertEntriesAtEnd);
            return this;
        }

        @Override
        public ListOption.Builder<T> flag(OptionFlag... flags) {
            delegate.flag(flags);
            return this;
        }

        @Override
        public ListOption.Builder<T> flags(@NonNull Collection<OptionFlag> flags) {
            delegate.flags(flags);
            return this;
        }

        @Override
        public ListOption.Builder<T> collapsed(boolean collapsed) {
            delegate.collapsed(collapsed);
            return this;
        }

        @Override
        public ListOption.Builder<T> addListener(@NonNull OptionEventListener<List<T>> listener) {
            delegate.addListener(listener);
            return this;
        }

        @Override
        public ListOption.Builder<T> addListeners(@NonNull Collection<OptionEventListener<List<T>>> listeners) {
            delegate.addListeners(listeners);
            return this;
        }

        @Override
        public ListOption.Builder<T> listener(@NonNull BiConsumer<Option<List<T>>, List<T>> listener) {
            delegate.listener(listener);
            return this;
        }

        @Override
        public ListOption.Builder<T> listeners(@NonNull Collection<BiConsumer<Option<List<T>>, List<T>>> listeners) {
            delegate.listeners(listeners);
            return this;
        }

        @Override
        public ListOption<T> build() {
            ListOption<T> option = delegate.build();
            PRESET_OPTIONS.add(option);
            return option;
        }
    }
}
