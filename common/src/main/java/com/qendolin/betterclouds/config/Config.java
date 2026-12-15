package com.qendolin.betterclouds.config;

import com.google.gson.*;
import com.qendolin.betterclouds.compat.BigGlobeCompat;
import com.qendolin.betterclouds.compat.MiddleEarthCompat;
import com.qendolin.betterclouds.config.compat.SereneSeasonsConfig;
import com.qendolin.betterclouds.generator.Sampler;
import dev.isxander.yacl3.api.NameableEnum;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.IdentifierException;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Config {
    public static final InstanceCreator<Config> INSTANCE_CREATOR = _ -> new Config();
    public static final RegistryKeySerializer REGISTRY_KEY_SERIALIZER = new RegistryKeySerializer();

    public List<CloudPreset> cloudPresets = List.of(new CloudPreset());

    public static class CloudPreset {
        @SerialEntry
        public final SereneSeasonsConfig sereneSeasonsConfig = new SereneSeasonsConfig();
        @SerialEntry
        public int migrationVersion = 0;
        @SerialEntry
        public boolean enabled = true;
        @SerialEntry
        public float randomPlacement = 1.0f;
        @SerialEntry
        public float fuzziness = 1.0f;
        @SerialEntry
        public float yRange = 64f;
        @SerialEntry
        public float yOffset = 0f;
        @SerialEntry
        public float bottomSparsity = 0f;
        @SerialEntry
        public float sparsity = 0f;
        @SerialEntry
        public float spacing = 4.2f;
        @SerialEntry
        public float sizeXZ = 16f;
        @SerialEntry
        public float sizeY = 8f;
        @SerialEntry
        public float travelSpeed = 0.03f;
        @SerialEntry
        public float windEffectFactor = 1.0f;
        @SerialEntry
        public float windSpeedFactor = 0.8f;
        @SerialEntry
        public float colorVariationFactor = 0.8f;
        @SerialEntry
        public boolean celestialBodyHalo = true;
        @SerialEntry
        public float sunHaloSizeMultiplier = 1f;
        @SerialEntry
        public float moonHaloSizeMultiplier = 1f;
        @SerialEntry
        public boolean nearCloudFade = false;
        @SerialEntry
        public int chunkSize = 64;
        @SerialEntry
        public float samplingScale = 1;
        @SerialEntry
        public float scaleFalloffMin = 0.25f;
        @SerialEntry
        public float fogRangeFactor = 1f;
        @SerialEntry
        public float fogDensityFactor = 1f;
        @SerialEntry
        public float fogEndFactor = 1f;
        @SerialEntry
        public Config.TimeSource timeSource = Config.TimeSource.WORLD;
        @SerialEntry
        public boolean usePersistentBuffers = true;
        @SerialEntry
        public boolean useFrustumCulling = true;
        @SerialEntry
        public boolean useSamplerCaching = true;
        @SerialEntry
        public boolean irisSupport = true;
        @SerialEntry
        public boolean cloudOverride = true;
        @SerialEntry
        public boolean depthTest = false;
        @SerialEntry
        public int selectedPreset = 0;
        @SerialEntry
        public int selectedNoisePreset = 0;
        @SerialEntry
        public List<ResourceKey<DimensionType>> enabledDimensions = new ArrayList<>(getDefaultDimensions());
        @SerialEntry
        public boolean cloudsDisabledMessageEnabled = true;

        // shader preset
        @SerialEntry
        public float upscaleResolutionFactor = 1f;
        @SerialEntry
        public float gamma = 1f;
        @SerialEntry
        public float sunPathAngle = 0f;
        @SerialEntry
        public int sunriseStartTime = -785;
        @SerialEntry
        public int sunriseEndTime = 1163;
        @SerialEntry
        public int sunsetStartTime = 10837;
        @SerialEntry
        public int sunsetEndTime = 12785;
        @SerialEntry
        public float dayBrightness = 1f;
        @SerialEntry
        public float nightBrightness = 1f;
        @SerialEntry
        public float saturation = 1f;
        @SerialEntry
        public float opacity = 0.2f;
        @SerialEntry
        public float opacityFactor = 1f;
        @SerialEntry
        public float opacityExponent = 1.5f;
        @SerialEntry
        public float topColorRed = 1f;
        @SerialEntry
        public float topColorGreen = 1f;
        @SerialEntry
        public float topColorBlue = 1f;
        @SerialEntry
        public float bottomColorRed = 0.75f;
        @SerialEntry
        public float bottomColorGreen = 0.75f;
        @SerialEntry
        public float bottomColorBlue = 0.75f;
        @SerialEntry
        public float colorTransitionEnd = 0.1f;
        @SerialEntry
        public int worldCurvatureSize = 0;

        @SerialEntry
        public List<List<Integer>> octaves = List.of(Sampler.OCTAVE_OPTIONS[0]);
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
