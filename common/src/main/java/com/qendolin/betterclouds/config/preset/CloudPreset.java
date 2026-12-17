package com.qendolin.betterclouds.config.preset;

import com.google.gson.InstanceCreator;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.condition.AlwaysCondition;
import com.qendolin.betterclouds.config.condition.PresetCondition;
import com.qendolin.betterclouds.generator.Sampler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Builder(toBuilder = true)
@ToString
public class CloudPreset extends AbstractPresetConfig {
    public static final InstanceCreator<CloudPreset> INSTANCE_CREATOR = _ -> CloudPreset.builder().build();
    public static final String OCTAVE_DELIMITER = ", ";
    public static final Pattern COMMA_REGEX = Pattern.compile("\\s*,\\s*");
    /**
     * Matches the erroneous string in
     * <code>java.lang.NumberFormatException: For input string: "[erroneous string]"</code>
     * (but with double quotes included)
     */
    public static final Pattern BAD_STRING_PATTERN = Pattern.compile("(\".*\")");
    public static Exception lastException = null;

    @Builder.Default
    public PresetCondition applyCondition = new AlwaysCondition();

    @Builder.Default
    public SereneSeasonsConfig sereneSeasonsConfig = new SereneSeasonsConfig();
    @Builder.Default
    public float randomPlacement = 1.0f;
    @Builder.Default
    public float cloudiness = 0.5f;
    @Builder.Default
    public float fuzziness = 1.0f;
    @Builder.Default
    public float yRange = 64f;
    @Builder.Default
    public float yOffset = 0f;
    @Builder.Default
    public float bottomSparsity = 0f;
    @Builder.Default
    public float sparsity = 0f;
    @Builder.Default
    public float spacing = 4.2f;
    @Builder.Default
    public float sizeXZ = 16f;
    @Builder.Default
    public float sizeY = 8f;
    @Builder.Default
    public float travelSpeed = 0.03f;
    @Builder.Default
    public float windEffectFactor = 1.0f;
    @Builder.Default
    public float windSpeedFactor = 0.8f;
    @Builder.Default
    public float colorVariationFactor = 0.8f;
    @Builder.Default
    public boolean celestialBodyHalo = true;
    @Builder.Default
    public float sunHaloSizeMultiplier = 1f;
    @Builder.Default
    public float moonHaloSizeMultiplier = 1f;
    @Builder.Default
    public boolean nearCloudFade = false;
    @Builder.Default
    public int chunkSize = 64;
    @Builder.Default
    public float samplingScale = 1;
    @Builder.Default
    public float scaleFalloffMin = 0.25f;
    @Builder.Default
    public Config.TimeSource timeSource = Config.TimeSource.WORLD;
    @Builder.Default
    public boolean usePersistentBuffers = true;
    @Builder.Default
    public boolean useFrustumCulling = true;
    @Builder.Default
    public boolean useSamplerCaching = true;
    @Builder.Default
    public boolean irisSupport = true;
    @Builder.Default
    public boolean cloudOverride = true;
    @Builder.Default
    public boolean depthTest = false;
    @Builder.Default
    public List<ResourceKey<DimensionType>> enabledDimensions = new ArrayList<>(Config.getDefaultDimensions());
    @Builder.Default
    public boolean cloudsDisabledMessageEnabled = true;

    // shader preset
    @Builder.Default
    public float upscaleResolutionFactor = 1f;
    @Builder.Default
    public float gamma = 1f;
    @Builder.Default
    public float sunPathAngle = 0f;
    @Builder.Default
    public int sunriseStartTime = -785;
    @Builder.Default
    public int sunriseEndTime = 1163;
    @Builder.Default
    public int sunsetStartTime = 10837;
    @Builder.Default
    public int sunsetEndTime = 12785;
    @Builder.Default
    public float dayBrightness = 1f;
    @Builder.Default
    public float nightBrightness = 1f;
    @Builder.Default
    public float saturation = 1f;
    @Builder.Default
    public float opacity = 0.2f;
    @Builder.Default
    public float opacityFalloff = 1f;
    @Builder.Default
    public float topColorRed = 1f;
    @Builder.Default
    public float topColorGreen = 1f;
    @Builder.Default
    public float topColorBlue = 1f;
    @Builder.Default
    public float bottomColorRed = 0.75f;
    @Builder.Default
    public float bottomColorGreen = 0.75f;
    @Builder.Default
    public float bottomColorBlue = 0.75f;
    @Builder.Default
    public float colorTransitionEnd = 0.1f;
    @Builder.Default
    public int worldCurvatureSize = 0;

    @Builder.Default
    public List<List<Integer>> octaves = List.of(Sampler.OCTAVE_OPTIONS);

    public CloudPreset copy() {
        CloudPreset copy = toBuilder().build();
        copy.title = title;
        copy.key = key;
        copy.description = description;
        copy.editable = editable;
        copy.sereneSeasonsConfig = new SereneSeasonsConfig(sereneSeasonsConfig);
        copy.applyCondition = applyCondition == null ? new AlwaysCondition() : applyCondition.copy();
        copy.enabledDimensions = new ArrayList<>(enabledDimensions);
        copy.octaves = octaves.stream().map(ArrayList::new).collect(Collectors.toList());
        return copy;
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

    public static int approachInt(int current, int target, int transitionSteps) {
        int delta = target - current;
        if (Math.abs(delta) <= 1)
            return target;
        int floored = (int) Math.floor(approachDouble(current, target, transitionSteps));
        if (floored == current) floored += (int) Math.signum(delta);
        return floored;
    }

    public static float approachFloat(float current, float target, int transitionSteps) {
        return (float) approachDouble(current, target, transitionSteps);
    }

    public static double approachDouble(double current, double target, int transitionSteps) {
        double delta = target - current;
        if (Math.abs(delta) < 0.01 || transitionSteps == 0)
            return target;

        // formula: time-blind ease equation
        // x' = x + (1 - k^(1/n)) * (x_f - x)
        // n = number of steps, k = tunable constant determining animation speed
        return current + (1 - Math.pow(0.001, 1. / transitionSteps)) * delta;
    }
}