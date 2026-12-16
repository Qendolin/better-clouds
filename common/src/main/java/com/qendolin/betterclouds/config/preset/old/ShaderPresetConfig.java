package com.qendolin.betterclouds.config.preset.old;

import com.google.gson.InstanceCreator;
import com.qendolin.betterclouds.config.preset.AbstractPresetConfig;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
public class ShaderPresetConfig extends AbstractPresetConfig {
    public static final InstanceCreator<ShaderPresetConfig> INSTANCE_CREATOR = _ -> new ShaderPresetConfig();
    public static final ShaderPresetConfig EMPTY_PRESET = new ShaderPresetConfig();

    @SerialEntry
    public float upscaleResolutionFactor = 1f;
    @SerialEntry
    public float gamma = 1f;
    @SerialEntry
    public float sunPathAngle = 0f;
    @SerialEntry
    public int sunriseStartTime = -785;
    @SerialEntry
    public int sunriseEndTime = 1163;
    @SerialEntry
    public int sunsetStartTime = 10837;
    @SerialEntry
    public int sunsetEndTime = 12785;
    @SerialEntry
    public float dayBrightness = 1f;
    @SerialEntry
    public float nightBrightness = 1f;
    @SerialEntry
    public float saturation = 1f;
    @SerialEntry
    public float opacity = 0.2f;
    @SerialEntry
    public float opacityFactor = 1f;
    @SerialEntry
    public float opacityExponent = 1.5f;
    @SerialEntry
    public float topColorRed = 1f;
    @SerialEntry
    public float topColorGreen = 1f;
    @SerialEntry
    public float topColorBlue = 1f;
    @SerialEntry
    public float bottomColorRed = 0.75f;
    @SerialEntry
    public float bottomColorGreen = 0.75f;
    @SerialEntry
    public float bottomColorBlue = 0.75f;
    @SerialEntry
    public float colorTransitionEnd = 0.1f;
    @SerialEntry
    public int worldCurvatureSize = 0;

    public ShaderPresetConfig() {
        this("");
    }

    public ShaderPresetConfig(String title) {
        this.title = title;
    }

    public ShaderPresetConfig(ShaderPresetConfig other) {
        super(other);
        this.upscaleResolutionFactor = other.upscaleResolutionFactor;
        this.gamma = other.gamma;
        this.sunPathAngle = other.sunPathAngle;
        this.sunriseStartTime = other.sunriseStartTime;
        this.sunriseEndTime = other.sunriseEndTime;
        this.sunsetStartTime = other.sunsetStartTime;
        this.sunsetEndTime = other.sunsetEndTime;
        this.dayBrightness = other.dayBrightness;
        this.nightBrightness = other.nightBrightness;
        this.saturation = other.saturation;
        this.opacity = other.opacity;
        this.opacityFactor = other.opacityFactor;
        this.opacityExponent = other.opacityExponent;
        this.topColorRed = other.topColorRed;
        this.topColorGreen = other.topColorGreen;
        this.topColorBlue = other.topColorBlue;
        this.bottomColorRed = other.bottomColorRed;
        this.bottomColorGreen = other.bottomColorGreen;
        this.bottomColorBlue = other.bottomColorBlue;
        this.colorTransitionEnd = other.colorTransitionEnd;
        this.worldCurvatureSize = other.worldCurvatureSize;
    }

    public float gamma() {
        if (gamma > 0) {
            return gamma;
        } else {
            return -1 / gamma;
        }
    }

}
