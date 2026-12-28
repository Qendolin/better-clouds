package com.qendolin.betterclouds.compat;

import com.qendolin.betterclouds.BetterCloudsStatic;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;

public abstract class IrisCompat {
    public static IrisCompat instance;
    private static boolean isActive = false;

    public static void initialize() {
        if (instance != null) return;

        if (!ModLoaded.IRIS) {
            BetterCloudsStatic.getLogger().info("Iris: not loaded");
            instance = new IrisCompat() {
            };
            return;
        }

        BetterCloudsStatic.getLogger().info("Iris: initializing compat");

        boolean irisshadersPackage = false;
        try {
            Class.forName("net.irisshaders.iris.Iris");
            irisshadersPackage = true;
        } catch (ClassNotFoundException ignored) {
        }

        try {
            if (irisshadersPackage) {
                instance = new IrisCompatImpl();
            } else {
                throw new RuntimeException("net.irisshaders.iris package not found");
            }
        } catch (Throwable e) {
            BetterCloudsStatic.getLogger().error("Iris version not compatible", e);
        }

        if (instance == null) {
            instance = new IrisCompat() {
            };
        } else {
            IrisCompat.isActive = true;
        }
    }

    public static boolean isActive() {
        return isActive;
    }

    public boolean isShadersEnabled() {
        return false;
    }

    public boolean isFrustumCullingDisabled() {
        return false;
    }

    public WorldRenderingPipeline getPipeline() {
        return null;
    }

    public CloudRenderTarget getIrisRenderTarget() {
        return null;
    }

    public record CloudRenderTarget(com.mojang.renderpearl.api.textures.GpuTextureView colorTexView,
                                    com.mojang.renderpearl.api.textures.GpuTextureView depthTexView) {
    }
}
