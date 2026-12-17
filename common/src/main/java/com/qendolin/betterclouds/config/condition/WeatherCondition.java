package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.mixin.provider.CloudinessProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public class WeatherCondition implements PresetCondition {
    public enum WeatherType {CLEAR, RAIN, THUNDER}
    public WeatherType type;

    public WeatherCondition(WeatherType type) {
        this.type = type;
    }

    @Override
    public boolean shouldApply() {
        ClientLevel world = Minecraft.getInstance().level;
        if (world == null)
            return false;

        if (type == WeatherType.THUNDER)
            return CloudinessProvider.getTrueThunderGradient(world) > 0.5;
        if (type == WeatherType.RAIN)
            return CloudinessProvider.getTrueRainGradient(world) > 0.5;
        return CloudinessProvider.getTrueRainGradient(world) < 0.5;
    }
}
