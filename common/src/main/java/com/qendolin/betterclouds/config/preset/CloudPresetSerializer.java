package com.qendolin.betterclouds.config.preset;

import com.google.gson.*;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.ConfigManager;

import java.lang.reflect.Type;

public final class CloudPresetSerializer implements JsonSerializer<CloudPreset> {
    public static final CloudPresetSerializer INSTANCE = new CloudPresetSerializer();
    private static final Gson DELEGATE = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();

    private CloudPresetSerializer() {
    }

    public static CloudPreset defaultPreset(Config config) {
        if (config.conditionalPresets.isEmpty()) return null;
        return config.findSavedPreset(config.conditionalPresets.getLast().presetKey);
    }

    public static CloudPreset defaultsFor(Config config, CloudPreset src) {
        CloudPreset defaultPreset = defaultPreset(config);
        return src != null && src.equals(defaultPreset) ? CloudPreset.DEFAULT : defaultPreset;
    }

    @Override
    public JsonElement serialize(CloudPreset src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject object = DELEGATE.toJsonTree(src, typeOfSrc).getAsJsonObject();
        JsonObject defaults = DELEGATE.toJsonTree(defaultsFor(ConfigManager.instance(), src)).getAsJsonObject();

        object.entrySet().removeIf(e -> e.getValue().equals(defaults.get(e.getKey())));
        return object;
    }
}
