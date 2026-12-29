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

    @Override
    public JsonElement serialize(CloudPreset src, Type typeOfSrc, JsonSerializationContext context) {
        CloudPreset defaultPreset = ConfigManager.instance().findSavedPreset(ConfigManager.instance().conditionalPresets.getLast().presetKey);
        JsonObject object = DELEGATE.toJsonTree(src, typeOfSrc).getAsJsonObject();
        JsonObject defaults = DELEGATE.toJsonTree(src.equals(defaultPreset) ? CloudPreset.DEFAULT : defaultPreset).getAsJsonObject();

        object.entrySet().removeIf(e -> e.getValue().equals(defaults.get(e.getKey())));
        return object;
    }
}
