package com.qendolin.betterclouds.config.preset;

import com.google.gson.*;
import com.qendolin.betterclouds.config.ConfigV2;
import net.minecraft.resources.ResourceKey;

import java.lang.reflect.Type;

public final class CloudPresetSerializer implements JsonSerializer<CloudPreset> {
    public static final CloudPresetSerializer INSTANCE = new CloudPresetSerializer();
    private static final Gson DELEGATE = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .registerTypeAdapter(ResourceKey.class, ConfigV2.REGISTRY_KEY_SERIALIZER)
            .create();

    private CloudPresetSerializer() {
    }

    public static CloudPreset defaultPreset(ConfigV2 config) {
        if (config.conditionalPresets.isEmpty()) return null;
        return config.findSavedPreset(config.conditionalPresets.getLast().presetKey);
    }

    public static CloudPreset defaultsFor(ConfigV2 config, CloudPreset src) {
        CloudPreset defaultPreset = defaultPreset(config);
        return src != null && src.equals(defaultPreset) ? CloudPreset.DEFAULT : defaultPreset;
    }

    @Override
    public JsonElement serialize(CloudPreset src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject object = DELEGATE.toJsonTree(src, typeOfSrc).getAsJsonObject();
        JsonObject defaults = DELEGATE.toJsonTree(CloudPreset.DEFAULT).getAsJsonObject();

        object.entrySet().removeIf(e -> e.getValue().equals(defaults.get(e.getKey())));
        return object;
    }
}
