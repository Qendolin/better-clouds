package com.qendolin.betterclouds.config.preset.old;

import com.google.gson.InstanceCreator;
import com.qendolin.betterclouds.config.preset.AbstractPresetConfig;
import com.qendolin.betterclouds.generator.Sampler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
public class NoisePresetConfig extends AbstractPresetConfig {
    public static final InstanceCreator<NoisePresetConfig> INSTANCE_CREATOR = _ -> new NoisePresetConfig();
    public static final NoisePresetConfig EMPTY_PRESET = new NoisePresetConfig();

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
}
