package com.qendolin.betterclouds.mixin.provider;

import com.qendolin.betterclouds.compat.ModLoaded;
import com.qendolin.betterclouds.mixin.duck.WorldDuck;
import net.minecraft.client.multiplayer.ClientLevel;

public abstract class CloudinessProvider {
    public static float getTrueRainGradient(ClientLevel world) {
        if (ModLoaded.HEAD_IN_THE_CLOUDS) {
            return ((WorldDuck) world).betterclouds$getOriginalRainGradient(0);
        }
        return world.getRainLevel(0);
    }

    public static float getTrueThunderGradient(ClientLevel world) {
        if (ModLoaded.HEAD_IN_THE_CLOUDS) {
            return ((WorldDuck) world).betterclouds$getOriginalThunderGradient(0);
        }
        return world.getThunderLevel(0);
    }
}
