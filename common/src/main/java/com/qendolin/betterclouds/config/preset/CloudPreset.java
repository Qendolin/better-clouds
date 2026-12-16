package com.qendolin.betterclouds.config.preset;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.generator.Sampler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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

    @SerialEntry
    public SereneSeasonsConfig sereneSeasonsConfig = new SereneSeasonsConfig();
    @SerialEntry
    public int migrationVersion = 0;
    @SerialEntry
    public boolean enabled = true;
    @SerialEntry
    public float randomPlacement = 1.0f;
    @SerialEntry
    public float fuzziness = 1.0f;
    @SerialEntry
    public float yRange = 64f;
    @SerialEntry
    public float yOffset = 0f;
    @SerialEntry
    public float bottomSparsity = 0f;
    @SerialEntry
    public float sparsity = 0f;
    @SerialEntry
    public float spacing = 4.2f;
    @SerialEntry
    public float sizeXZ = 16f;
    @SerialEntry
    public float sizeY = 8f;
    @SerialEntry
    public float travelSpeed = 0.03f;
    @SerialEntry
    public float windEffectFactor = 1.0f;
    @SerialEntry
    public float windSpeedFactor = 0.8f;
    @SerialEntry
    public float colorVariationFactor = 0.8f;
    @SerialEntry
    public boolean celestialBodyHalo = true;
    @SerialEntry
    public float sunHaloSizeMultiplier = 1f;
    @SerialEntry
    public float moonHaloSizeMultiplier = 1f;
    @SerialEntry
    public boolean nearCloudFade = false;
    @SerialEntry
    public int chunkSize = 64;
    @SerialEntry
    public float samplingScale = 1;
    @SerialEntry
    public float scaleFalloffMin = 0.25f;
    @SerialEntry
    public float fogRangeFactor = 1f;
    @SerialEntry
    public float fogDensityFactor = 1f;
    @SerialEntry
    public float fogEndFactor = 1f;
    @SerialEntry
    public Config.TimeSource timeSource = Config.TimeSource.WORLD;
    @SerialEntry
    public boolean usePersistentBuffers = true;
    @SerialEntry
    public boolean useFrustumCulling = true;
    @SerialEntry
    public boolean useSamplerCaching = true;
    @SerialEntry
    public boolean irisSupport = true;
    @SerialEntry
    public boolean cloudOverride = true;
    @SerialEntry
    public boolean depthTest = false;
    @SerialEntry
    public List<ResourceKey<DimensionType>> enabledDimensions = new ArrayList<>(Config.getDefaultDimensions());
    @SerialEntry
    public boolean cloudsDisabledMessageEnabled = true;

    // shader preset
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

    @SerialEntry
    public List<List<Integer>> octaves = List.of(Sampler.OCTAVE_OPTIONS[0]);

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
}