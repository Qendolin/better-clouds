package com.qendolin.betterclouds.config.preset;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.condition.PresetCondition;
import com.qendolin.betterclouds.generator.Sampler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@EqualsAndHashCode
@Builder(toBuilder = true)
public class CloudPreset {
    public static final String OCTAVE_DELIMITER = ", ";
    public static final Pattern COMMA_REGEX = Pattern.compile("\\s*,\\s*");
    /**
     * Matches the erroneous string in
     * <code>java.lang.NumberFormatException: For input string: "[erroneous string]"</code>
     * (but with double quotes included)
     */
    public static final Pattern BAD_STRING_PATTERN = Pattern.compile("(\".*\")");
    public static Exception lastException = null;

    @SerialEntry @Builder.Default
    public PresetCondition applyCondition = PresetCondition.ALWAYS;

    @SerialEntry @Builder.Default
    public SereneSeasonsConfig sereneSeasonsConfig = new SereneSeasonsConfig();
    @SerialEntry @Builder.Default
    public boolean enabled = true;
    @SerialEntry @Builder.Default
    public float randomPlacement = 1.0f;
    @SerialEntry @Builder.Default
    public float cloudiness = 0.5f;
    @SerialEntry @Builder.Default
    public float fuzziness = 1.0f;
    @SerialEntry @Builder.Default
    public float yRange = 64f;
    @SerialEntry @Builder.Default
    public float yOffset = 0f;
    @SerialEntry @Builder.Default
    public float bottomSparsity = 0f;
    @SerialEntry @Builder.Default
    public float sparsity = 0f;
    @SerialEntry @Builder.Default
    public float spacing = 4.2f;
    @SerialEntry @Builder.Default
    public float sizeXZ = 16f;
    @SerialEntry @Builder.Default
    public float sizeY = 8f;
    @SerialEntry @Builder.Default
    public float travelSpeed = 0.03f;
    @SerialEntry @Builder.Default
    public float windEffectFactor = 1.0f;
    @SerialEntry @Builder.Default
    public float windSpeedFactor = 0.8f;
    @SerialEntry @Builder.Default
    public float colorVariationFactor = 0.8f;
    @SerialEntry @Builder.Default
    public boolean celestialBodyHalo = true;
    @SerialEntry @Builder.Default
    public float sunHaloSizeMultiplier = 1f;
    @SerialEntry @Builder.Default
    public float moonHaloSizeMultiplier = 1f;
    @SerialEntry @Builder.Default
    public boolean nearCloudFade = false;
    @SerialEntry @Builder.Default
    public int chunkSize = 64;
    @SerialEntry @Builder.Default
    public float samplingScale = 1;
    @SerialEntry @Builder.Default
    public float scaleFalloffMin = 0.25f;
    @SerialEntry @Builder.Default
    public float fogRangeFactor = 1f;
    @SerialEntry @Builder.Default
    public float fogDensityFactor = 1f;
    @SerialEntry @Builder.Default
    public float fogEndFactor = 1f;
    @SerialEntry @Builder.Default
    public Config.TimeSource timeSource = Config.TimeSource.WORLD;
    @SerialEntry @Builder.Default
    public boolean usePersistentBuffers = true;
    @SerialEntry @Builder.Default
    public boolean useFrustumCulling = true;
    @SerialEntry @Builder.Default
    public boolean useSamplerCaching = true;
    @SerialEntry @Builder.Default
    public boolean irisSupport = true;
    @SerialEntry @Builder.Default
    public boolean cloudOverride = true;
    @SerialEntry @Builder.Default
    public boolean depthTest = false;
    @SerialEntry @Builder.Default
    public List<ResourceKey<DimensionType>> enabledDimensions = new ArrayList<>(Config.getDefaultDimensions());
    @SerialEntry @Builder.Default
    public boolean cloudsDisabledMessageEnabled = true;

    // shader preset
    @SerialEntry @Builder.Default
    public float upscaleResolutionFactor = 1f;
    @SerialEntry @Builder.Default
    public float gamma = 1f;
    @SerialEntry @Builder.Default
    public float sunPathAngle = 0f;
    @SerialEntry @Builder.Default
    public int sunriseStartTime = -785;
    @SerialEntry @Builder.Default
    public int sunriseEndTime = 1163;
    @SerialEntry @Builder.Default
    public int sunsetStartTime = 10837;
    @SerialEntry @Builder.Default
    public int sunsetEndTime = 12785;
    @SerialEntry @Builder.Default
    public float dayBrightness = 1f;
    @SerialEntry @Builder.Default
    public float nightBrightness = 1f;
    @SerialEntry @Builder.Default
    public float saturation = 1f;
    @SerialEntry @Builder.Default
    public float opacity = 0.2f;
    @SerialEntry @Builder.Default
    public float opacityFactor = 1f;
    @SerialEntry @Builder.Default
    public float opacityExponent = 1.5f;
    @SerialEntry @Builder.Default
    public float topColorRed = 1f;
    @SerialEntry @Builder.Default
    public float topColorGreen = 1f;
    @SerialEntry @Builder.Default
    public float topColorBlue = 1f;
    @SerialEntry @Builder.Default
    public float bottomColorRed = 0.75f;
    @SerialEntry @Builder.Default
    public float bottomColorGreen = 0.75f;
    @SerialEntry @Builder.Default
    public float bottomColorBlue = 0.75f;
    @SerialEntry @Builder.Default
    public float colorTransitionEnd = 0.1f;
    @SerialEntry @Builder.Default
    public int worldCurvatureSize = 0;

    @SerialEntry @Builder.Default
    public List<List<Integer>> octaves = List.of(Sampler.OCTAVE_OPTIONS);

    public CloudPreset copy() {
        return toBuilder().build();
    }

    public List<String> octavesToStringList() {
        return octaves.stream()
                .map(octave -> octave.stream().map(Object::toString).collect(Collectors.joining(OCTAVE_DELIMITER)))
                .toList();
    }

    public boolean octavesFromStringList(List<String> octaves) {
        try {
            // maybe fix: exception used as control flow
            if (octaves.isEmpty()) throw new IllegalArgumentException("Octaves cannot be empty");

            try {
                this.octaves = octaves.stream()
                        .map(octave -> Arrays.stream(COMMA_REGEX.split(octave))
                                .map(Integer::valueOf).toList()).toList();
            } catch (NumberFormatException e) {
                String s = e.getMessage();
                Matcher m = BAD_STRING_PATTERN.matcher(s);
                throw new NumberFormatException(m.find() ? m.group(1) + " is not an integer" : s);
            }
            return true;
        } catch (Exception e) {
            BetterCloudsStatic.getLogger().info("Invalid config, reverting to last config", e);
            lastException = e;
        }
        return false;
    }

    public int blockDistance() {
        return Minecraft.getInstance().options.cloudRange().get() * 16;
    }

    public long getCloudTicks(long clientTicks) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return clientTicks;
        return switch (timeSource) {
            case WORLD -> client.level.getDefaultClockTime();
            case PLAYTIME -> client.level.getGameTime();
            case RENDERER -> clientTicks;
        };
    }

    public static int approachInt(int from, int to, int transitionSteps) {
        int delta = to - from;
        if (Math.abs(delta) <= 1)
            return to;
        int floored = (int) Math.floor(approachDouble(from, to, transitionSteps));
        if (floored == 0) floored = (int) Math.signum(delta);
        return floored;
    }

    public static float approachFloat(float from, float to, int transitionSteps) {
        return (float) approachDouble(from, to, transitionSteps);
    }

    public static double approachDouble(double from, double to, int transitionSteps) {
        double delta = to - from;
        if (Math.abs(delta) < 0.01)
            return to;
        return Math.pow(delta, 1. / transitionSteps) * delta;
    }
}