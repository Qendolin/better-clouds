package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.mixin.provider.CloudinessProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public class WeatherCondition implements PresetCondition {
    public enum WeatherType {CLEAR, RAIN, THUNDER}
    public WeatherType weatherType;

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
            return CloudinessProvider.getTrueRainGradient(world) > 0.5;
        return CloudinessProvider.getTrueRainGradient(world) < 0.5;
    }
}
