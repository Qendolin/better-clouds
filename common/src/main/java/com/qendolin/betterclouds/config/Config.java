package com.qendolin.betterclouds.config;

import com.google.gson.*;
import com.qendolin.betterclouds.compat.BigGlobeCompat;
import com.qendolin.betterclouds.compat.MiddleEarthCompat;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import dev.isxander.yacl3.api.NameableEnum;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;
import net.minecraft.IdentifierException;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;

import java.lang.reflect.Type;
import java.util.List;

@EqualsAndHashCode
public class Config {
    public static final InstanceCreator<Config> INSTANCE_CREATOR = _ -> new Config();
    public static final RegistryKeySerializer REGISTRY_KEY_SERIALIZER = new RegistryKeySerializer();

    @SerialEntry
    public boolean editable = true;
    @SerialEntry
    public List<CloudPreset> cloudPresets = List.of(CloudPreset.builder().build());
    @SerialEntry
    public int transitionTime = 100;

    @EqualsAndHashCode.Exclude
    private int activePresetInd, prevPresetInd;
    @EqualsAndHashCode.Exclude
    private int activeTransitionTime = 0;

    @EqualsAndHashCode.Exclude
    private CloudPreset interpolatedPreset = null;
    public CloudPreset preset() {
        if (interpolatedPreset == null) {
            interpolatedPreset = cloudPresets.getFirst();
            activeTransitionTime = 0;
        }
        if (activeTransitionTime++ >= transitionTime) {
            activeTransitionTime = 0;
            prevPresetInd = activePresetInd;
        }
        if (activePresetInd != prevPresetInd) {
            ConfigInterpolator.interpolate(
                    cloudPresets.get(prevPresetInd),
                    cloudPresets.get(activePresetInd),
                    (float) activeTransitionTime / transitionTime,
                    interpolatedPreset
            );
        }
        return interpolatedPreset;
    }

    public static List<ResourceKey<DimensionType>> getDefaultDimensions() {
        return List.of(
                BuiltinDimensionTypes.OVERWORLD,
                BigGlobeCompat.DIMENSION_KEY,
                MiddleEarthCompat.DIMENSION_KEY);
    }

    public enum TimeSource implements NameableEnum {
        WORLD, PLAYTIME, RENDERER;

        @Override
        public Component getDisplayName() {
            return Component.translatable("betterclouds.config.entry.timeSource.option." + name().toLowerCase());
        }
    }

    public static class RegistryKeySerializer implements JsonSerializer<ResourceKey<DimensionType>>, JsonDeserializer<ResourceKey<DimensionType>> {
        RegistryKeySerializer() {
        }

        @Override
        public ResourceKey<DimensionType> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (!json.isJsonPrimitive() || !json.getAsJsonPrimitive().isString())
                throw new JsonParseException("RegistryKey must be a string");
            try {
                Identifier id = Identifier.parse(json.getAsString());
                return ResourceKey.create(Registries.DIMENSION_TYPE, id);
            } catch (IdentifierException e) {
                throw new JsonParseException("Invalid RegistryKey: " + e.getMessage());
            }
        }

        @Override
        public JsonElement serialize(ResourceKey<DimensionType> src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.identifier().toString());
        }
    }
}
