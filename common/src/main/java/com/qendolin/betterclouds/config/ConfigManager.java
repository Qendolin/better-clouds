package com.qendolin.betterclouds.config;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.qendolin.betterclouds.BetterCloudsStatic;
import com.qendolin.betterclouds.config.condition.PresetCondition;
import com.qendolin.betterclouds.config.condition.PresetConditions;
import com.qendolin.betterclouds.config.migration.*;
import com.qendolin.betterclouds.config.preset.*;
import com.qendolin.betterclouds.config.preset.old.NoisePresetConfig;
import com.qendolin.betterclouds.config.preset.old.ShaderPresetConfig;
import com.qendolin.betterclouds.platform.ModLoader;
import com.qendolin.betterclouds.util.PreLaunchGuard;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.io.FilenameUtils;

import java.io.File;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.IntFunction;

public class ConfigManager {
    public static final IntFunction<Path> CONFIG_PATH = version -> ModLoader.getConfigDir().resolve("betterclouds-v" + version + ".json");
    public static final IntFunction<Identifier> CONFIG_ID = version -> Identifier.fromNamespaceAndPath(BetterCloudsStatic.MODID, "betterclouds-v" + version);
    public static final int VERSION = 2;

    private static ConfigClassHandler<ConfigV2> config;
    private static ConfigClassHandler<ConfigV1> configOld;

    static {
        PreLaunchGuard.check();
    }

    public static ConfigClassHandler<ConfigV2> handler() {
        if (config == null) {
            throw new IllegalStateException("Config accessed before it was initialized");
        }
        return config;
    }

    public static ConfigV2 instance() {
        if (config == null) {
            throw new IllegalStateException("Config accessed before it was initialized");
        }
        return config.instance();
    }

    public static CloudPreset preset() {
        return config.instance().preset();
    }

    public static boolean isInitialized() {
        return config != null;
    }

    public static void initialize() {
        if (!BetterCloudsStatic.IS_CLIENT || isInitialized()) return;

        config = buildConfig(ConfigV2.class, ConfigV2.INSTANCE_CREATOR, 2);
        configOld = buildConfig(ConfigV1.class, ConfigV1.INSTANCE_CREATOR, 1);
    }

    public static <T> ConfigClassHandler<T> buildConfig(Class<T> configClass, InstanceCreator<T> instanceCreator, int version) {
        return ConfigClassHandler.createBuilder(configClass)
                .id(CONFIG_ID.apply(version))
                .serializer(config -> GsonConfigSerializerBuilder.create(config)
                        .appendGsonBuilder(b -> b
                                .setStrictness(Strictness.LENIENT)
                                .serializeNulls()
                                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                                .registerTypeAdapter(configClass, instanceCreator)
                                .registerTypeAdapter(CloudPreset.class, CloudPreset.INSTANCE_CREATOR)
                                .registerTypeAdapter(CloudPreset.class, CloudPresetSerializer.INSTANCE)
                                .registerTypeAdapter(ShaderPresetConfig.class, ShaderPresetConfig.INSTANCE_CREATOR)
                                .registerTypeAdapter(NoisePresetConfig.class, NoisePresetConfig.INSTANCE_CREATOR)
                                .registerTypeAdapter(ResourceKey.class, ConfigV2.REGISTRY_KEY_SERIALIZER)
                                .registerTypeAdapter(PresetCondition.class, PresetConditions.ADAPTER)
                                .registerTypeAdapter(
                                        new TypeToken<List<CloudPreset>>() {
                                        }.getType(),
                                        new PresetListSerializer<CloudPreset>()
                                )
                                .registerTypeAdapter(
                                        new TypeToken<List<ShaderPresetConfig>>() {
                                        }.getType(),
                                        new PresetListSerializer<ShaderPresetConfig>()
                                )
                                .registerTypeAdapter(
                                        new TypeToken<List<NoisePresetConfig>>() {
                                        }.getType(),
                                        new PresetListSerializer<NoisePresetConfig>()
                                )
                        )
                        .setPath(CONFIG_PATH.apply(version))
                        .setJson5(false)
                        .build())
                .build();
    }

    public static void loadWithFailureBackup() {
        assert config != null;

        if (tryMigrateV1Config()) return;

        File file = CONFIG_PATH.apply(VERSION).toFile();
        try {
            config.load();
            MigrationsV2.migrate(config.instance());
            return;
        } catch (Exception e) {
            BetterCloudsStatic.getLogger().error("Failed to load config", e);
        }

        if (file.exists() && file.isFile()) {
            String backupName = FilenameUtils.getBaseName(file.getName()) +
                    "-backup-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date()) +
                    "." + FilenameUtils.getExtension(file.getName());
            Path backup = Path.of(CONFIG_PATH.apply(VERSION).toAbsolutePath().getParent().toString(), backupName);
            try {
                Files.copy(file.toPath(), backup, StandardCopyOption.REPLACE_EXISTING);
                BetterCloudsStatic.getLogger().info("Created config backup at: {}", backup);
            } catch (Exception backupException) {
                BetterCloudsStatic.getLogger().error("Failed to create config backup: ", backupException);
            }
        } else if (file.exists()) {
            if (file.delete())
                BetterCloudsStatic.getLogger().info("Deleted old config");
        }

        try {
            config.save();
            BetterCloudsStatic.getLogger().info("Created new config");
            config.load();
        } catch (Exception loadException) {
            BetterCloudsStatic.getLogger().error("Failed to load config again, please report this issue: ", loadException);
        }
    }

    public static boolean tryMigrateV1Config() {
        if (CONFIG_PATH.apply(2).toFile().exists()) return false;
        if (!CONFIG_PATH.apply(1).toFile().exists()) return false;
        try {
            configOld.load();
            MigrationsV1.migrate(configOld.instance());
            MigrationsV2.applyConfigV1(configOld.instance());
            MigrationsV2.migrate(config.instance());
            config.save();
            BetterCloudsStatic.getLogger().info("Config V1 migration successful");
            return true;
        } catch (Exception e) {
            BetterCloudsStatic.getLogger().warn("Failed to migrate V1 config: {}", e);
        }
        return false;
    }
}
