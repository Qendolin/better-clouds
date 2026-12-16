package com.qendolin.betterclouds.config.condition;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gson adapter for polymorphic {@link PresetCondition} fields.
 * <p>
 * Conditions are written as flat JSON objects with a {@code "type"} discriminator:
 * <pre>{@code
 * {"type": "serene_seasons", "transition_days": 2.0}
 * }</pre>
 * The {@code "type"} field is reserved and is always overwritten with the registered id.
 */
public final class PresetConditionAdapter implements JsonSerializer<PresetCondition>, JsonDeserializer<PresetCondition> {
    private static final String TYPE = "type";

    private final Map<String, Class<? extends PresetCondition>> types;
    private final Map<Class<?>, String> ids;

    /**
     * @param types registered condition implementations, keyed by their JSON type id
     */
    public PresetConditionAdapter(Map<String, Class<? extends PresetCondition>> types) {
        this.types = Map.copyOf(types);
        this.ids = this.types.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    @Override
    public JsonElement serialize(PresetCondition src, Type typeOfSrc, JsonSerializationContext context) {
        Class<? extends PresetCondition> type = src.getClass();
        String id = ids.get(type);
        if (id == null)
            throw new JsonParseException("Unregistered preset condition type: " + type.getName());

        JsonObject json = context.serialize(src, type).getAsJsonObject();
        json.addProperty(TYPE, id);
        return json;
    }

    @Override
    public PresetCondition deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        if (!json.isJsonObject())
            throw new JsonParseException("Preset condition must be a JSON object");

        JsonElement typeElement = json.getAsJsonObject().get(TYPE);
        if (typeElement == null || !typeElement.isJsonPrimitive() || !typeElement.getAsJsonPrimitive().isString())
            throw new JsonParseException("Preset condition is missing string field \"" + TYPE + "\"");

        String id = typeElement.getAsString();
        Class<? extends PresetCondition> type = types.get(id);
        if (type == null)
            throw new JsonParseException("Unknown preset condition type: " + id);

        // Delegate to the concrete class, never back to PresetCondition, to avoid infinite recursion.
        return context.deserialize(json, type);
    }
}
