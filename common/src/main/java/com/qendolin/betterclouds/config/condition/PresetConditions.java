package com.qendolin.betterclouds.config.condition;

import java.util.*;
import java.util.function.Supplier;

/**
 * Registry of built-in {@link PresetCondition} implementations.
 * <p>
 * Each implementation needs a stable JSON id here. The id is written to the {@code "type"}
 * field and is what data packs and config files reference.
 */
public final class PresetConditions {
    private static final Map<String, Entry> TYPES = new LinkedHashMap<>();
    static {
        register("always", AlwaysCondition.class, AlwaysCondition::new);
        register("weather", WeatherCondition.class, WeatherCondition::new);
//        register("precipitation", PrecipitationCondition.class, PrecipitationCondition::new);
    }

    public static final PresetConditionAdapter ADAPTER = new PresetConditionAdapter(
            TYPES.entrySet().stream().collect(
                    LinkedHashMap::new,
                    (map, entry) -> map.put(entry.getKey(), entry.getValue().type()),
                    Map::putAll
            )
    );

    private PresetConditions() {
    }

    private static void register(String id, Class<? extends PresetCondition> type, Supplier<PresetCondition> factory) {
        TYPES.put(id, new Entry(type, factory));
    }

    public static List<String> typeIds() {
        return List.copyOf(TYPES.keySet());
    }

    public static String typeId(PresetCondition condition) {
        if (condition == null) return "always";
        for (Map.Entry<String, Entry> entry : TYPES.entrySet()) {
            if (entry.getValue().type().isInstance(condition)) {
                return entry.getKey();
            }
        }
        return "always";
    }

    public static int indexOf(PresetCondition condition) {
        String id = typeId(condition);
        int index = 0;
        for (String typeId : TYPES.keySet()) {
            if (typeId.equals(id)) return index;
            index++;
        }
        return 0;
    }

    public static PresetCondition create(String id) {
        Entry entry = TYPES.get(id);
        if (entry == null) return new AlwaysCondition();
        return entry.factory().get();
    }

    private record Entry(Class<? extends PresetCondition> type, Supplier<PresetCondition> factory) {
    }
}
