package com.qendolin.betterclouds.config.migration;

import com.qendolin.betterclouds.compat.BigGlobeCompat;
import com.qendolin.betterclouds.compat.MiddleEarthCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MigrationsV1 {
    private static final List<Consumer<ConfigV1>> MIGRATIONS = new ArrayList<>();

    static {
        MIGRATIONS.add(config -> {
            if (!config.enabledDimensions.contains(BigGlobeCompat.DIMENSION_KEY)) {
                config.enabledDimensions.add(BigGlobeCompat.DIMENSION_KEY);
            }
        });
        MIGRATIONS.add(config -> {
            if (!config.enabledDimensions.contains(MiddleEarthCompat.DIMENSION_KEY)) {
                config.enabledDimensions.add(MiddleEarthCompat.DIMENSION_KEY);
            }
        });
        MIGRATIONS.add(_ -> {
            // this code used to migrate old color names to new color names
            // look at commit 839a162a562afd6af503a682a9ff253d1eec4f60 for earlier code
        });
        MIGRATIONS.add(_ -> {
            // goodbye opengl renderer
        });
        MIGRATIONS.add(config -> {
            // units are different from before
            config.shaderPreset().worldCurvatureSize = 0;
        });
        MIGRATIONS.add(config -> {
            // old code depth tested when clouds were nearly opaque
            config.depthTest = config.shaderPreset().opacity > 0.975;
        });
    }

    public static void migrate(ConfigV1 config) {
        try {
            while (config.migrationVersion < MIGRATIONS.size()) {
                MIGRATIONS.get(config.migrationVersion++).accept(config);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to migrate config at version " + config.migrationVersion, e);
        }
    }
}
