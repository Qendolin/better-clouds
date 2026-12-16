package com.qendolin.betterclouds.config.preset.old;

import com.google.gson.InstanceCreator;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.preset.AbstractPresetConfig;
import com.qendolin.betterclouds.generator.Sampler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
public class NoisePresetConfig extends AbstractPresetConfig {
    public static final InstanceCreator<NoisePresetConfig> INSTANCE_CREATOR = _ -> new NoisePresetConfig();
    public static final String OCTAVE_DELIMITER = ", ";
    public static final Pattern COMMA_REGEX = Pattern.compile("\\s*,\\s*");
    /**
     * Matches the erroneous string in
     * <code>java.lang.NumberFormatException: For input string: "[erroneous string]"</code>
     * (but with double quotes included)
     *
     */
    public static final Pattern BAD_STRING_PATTERN = Pattern.compile("(\".*\")");
    public static final NoisePresetConfig EMPTY_PRESET = new NoisePresetConfig();
    public static Exception lastException = null;

    @SerialEntry
    public List<List<Integer>> octaves = List.of(Sampler.OCTAVE_OPTIONS[0]);

    public NoisePresetConfig() {
        this("Default");
    }

    public NoisePresetConfig(String title) {
        this.title = title;
    }

    public NoisePresetConfig(NoisePresetConfig other) {
        super(other);
        this.octaves = other.octaves.stream()
                .map(octave -> new ArrayList<>(octave))
                .collect(Collectors.toList());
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

}
