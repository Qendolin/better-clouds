package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.config.ConfigV2;
import com.qendolin.betterclouds.mixin.provider.CloudinessProvider;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.gui.controllers.cycling.EnumController;
import lombok.EqualsAndHashCode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

@EqualsAndHashCode
public class WeatherCondition implements PresetCondition, WorldDependentCondition {
    public WeatherType weatherType;

    public WeatherCondition() {
        this(WeatherType.CLEAR);
    }

    public WeatherCondition(WeatherType weatherType) {
        this.weatherType = weatherType;
    }

    @Override
    public boolean shouldApply() {
        ClientLevel world = Minecraft.getInstance().level;
        if (world == null)
            return false;

        if (weatherType == WeatherType.THUNDER)
            return CloudinessProvider.getTrueThunderGradient(world) > 0.5;
        if (weatherType == WeatherType.RAIN)
            return CloudinessProvider.getTrueRainGradient(world) > 0.5 && CloudinessProvider.getTrueThunderGradient(world) < 0.5;
        return CloudinessProvider.getTrueRainGradient(world) < 0.5;
    }

    @Override
    public PresetCondition copy() {
        return new WeatherCondition(weatherType);
    }

    @Override
    public @Nullable Option<?> getOptionGUI(ConfigV2 config) {
        return Option.<WeatherType>createBuilder()
                .name(Component.translatable("betterclouds.config.entry.conditionData.weather"))
                .description(OptionDescription.of(
                        Component.translatable("betterclouds.config.entry.conditionData.weather.description")))
                .binding(
                        WeatherType.CLEAR,
                        () -> {
                            PresetCondition condition = config.selectedCondition();
                            return condition instanceof WeatherCondition weather ? weather.weatherType : WeatherType.CLEAR;
                        },
                        weatherType -> {
                            if (!config.selectedCloudPreset().editable) return;
                            PresetCondition condition = config.selectedCondition();
                            if (condition instanceof WeatherCondition weather) {
                                weather.weatherType = weatherType;
                            } else {
                                config.setSelectedCondition(new WeatherCondition(weatherType));
                            }
                        })
                .customController(option -> new EnumController<>(option, WeatherType.class))
                .addListener((option, _) -> option.applyValue())
                .build();
    }

    @Override
    public Component summary() {
        return weatherType.getDisplayName();
    }

    public enum WeatherType implements NameableEnum {
        CLEAR, RAIN/*, SNOW*/, THUNDER;

        @Override
        public Component getDisplayName() {
            return Component.translatable("betterclouds.config.entry.conditionData.weather.option." + name().toLowerCase());
        }
    }
}
