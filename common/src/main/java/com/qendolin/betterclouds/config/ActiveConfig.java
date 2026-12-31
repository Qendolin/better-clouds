package com.qendolin.betterclouds.config;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.condition.*;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.ConditionalPreset;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public final class ActiveConfig {
    private static CloudPreset interpolatedPreset = null;
    private static int transitionCooldownTimer = 0;
    private static CloudPreset lastActivePreset = null;

    private ActiveConfig() {
    }

    private static CloudPreset activePreset() {
        ConfigV2 config = ConfigManager.instance();
        if (config.savedPresets.isEmpty() || config.conditionalPresets.isEmpty()) {
            config.loadDefaultPresets();
            config.selectedPreset = 0;
        }
        for (ConditionalPreset conditional : config.conditionalPresets) {
            PresetCondition condition = conditional.condition == null ? new AlwaysCondition() : conditional.condition;
            if (!(condition instanceof WorldDependentCondition w && w.shouldApply())) continue;
            CloudPreset preset = config.findSavedPreset(conditional.presetKey);
            if (preset != null) return preset;
        }
        CloudPreset defaultPreset = config.findSavedPreset(ConfigV2.DEFAULT_PRESET_TITLE);
        if (defaultPreset != null) return defaultPreset;
        return config.savedPresets.getFirst();
    }

    @NotNull
    public static CloudPreset preset() {
        ConfigV2 config = ConfigManager.instance();
        if (config.savedPresets.isEmpty()) {
            if (interpolatedPreset == null) {
                interpolatedPreset = config.fallbackPreset().copy();
            }
            return interpolatedPreset;
        }
        if (interpolatedPreset == null) {
            interpolatedPreset = activePreset().copy();
            return interpolatedPreset;
        }
        return interpolatedPreset;
    }

    public static CloudPreset positionBasedPreset(int x, int y, int z) {
        ConfigV2 config = ConfigManager.instance();
        for (ConditionalPreset condPreset : config.conditionalPresets) {
            if (!(condPreset.condition instanceof PositionDependentCondition c && c.shouldApply(x, y, z))) continue;
            var sp = config.findSavedPreset(condPreset.presetKey);
            if (sp != null) return sp;
        }
        return preset();
    }

    public static void tickPreset() {
        ConfigV2 config = ConfigManager.instance();
        if (lastActivePreset != null)
            ConfigTransition.approach(interpolatedPreset, lastActivePreset, config.transitionTime);
        if (transitionCooldownTimer-- > 0) return;
        var ap = activePreset();
        if (lastActivePreset == null) interpolatedPreset = ap.copy();
        if (!ap.equals(lastActivePreset)) transitionCooldownTimer = config.transitionCooldown;
        lastActivePreset = ap;
    }
}
