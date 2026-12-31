package com.qendolin.betterclouds.generator;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.config.preset.CloudPreset;

import java.util.List;

public record GeneratorParams(float cloudiness, float sparsity, float fuzziness, float samplingScale, float spacing,
                              int chunkSize, float randomPlacement, float yRange, float bottomSparsity,
                              List<List<Integer>> noiseOctaves) {
    private static GeneratorParams lastParams;

    public static boolean paramsChanged() {
        CloudPreset p = ConfigManager.preset();
        var newParams = new GeneratorParams(p.cloudiness, p.sparsity, p.fuzziness, p.samplingScale, p.spacing, p.chunkSize,
                p.randomPlacement, p.yRange, p.bottomSparsity, p.noiseOctaves);
        boolean changed = !newParams.equals(lastParams);
        if (changed) {
            BetterCloudsStatic.getLogger().debug("Geometry settings changed, updating geometry");
            BetterCloudsStatic.getLogger().debug("Old config: {}", lastParams);
            BetterCloudsStatic.getLogger().debug("New config: {}", newParams);
        }
        lastParams = newParams;
        return changed;
    }

    public static GeneratorParams get() {
        return lastParams;
    }
}
