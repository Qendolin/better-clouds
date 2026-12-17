package com.qendolin.betterclouds.config.condition;

import java.util.Map;

/**
 * Registry of built-in {@link PresetCondition} implementations.
 * <p>
 * Each implementation needs a stable JSON id here. The id is written to the {@code "type"}
 * field and is what data packs and config files reference.
 */
public final class PresetConditions {
    private static final Map<String, Class<? extends PresetCondition>> TYPES = Map.of(
             "always", AlwaysCondition.class,
            "weather", WeatherCondition.class
    );

    public static final PresetConditionAdapter ADAPTER = new PresetConditionAdapter(TYPES);

    private PresetConditions() {
    }
}
