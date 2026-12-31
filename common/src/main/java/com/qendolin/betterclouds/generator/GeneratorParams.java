package com.qendolin.betterclouds.generator;

import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.ConfigManager;
import com.qendolin.betterclouds.config.preset.CloudPreset;

public record GeneratorParams(float cloudiness, float sparsity, float fuzziness, float samplingScale) {
    private static GeneratorParams lastParams;

    public static boolean paramsChanged() {
        CloudPreset p = ConfigManager.preset();
        var newParams = new GeneratorParams(p.cloudiness, p.sparsity, p.fuzziness, p.samplingScale);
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
