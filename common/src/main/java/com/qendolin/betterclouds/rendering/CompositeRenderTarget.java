package com.qendolin.betterclouds.rendering;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.qendolin.betterclouds.BetterCloudsStatic;
import net.minecraft.client.Minecraft;
import org.joml.Vector4f;

/**
 * A higher precision render target to fix <a href="https://github.com/Qendolin/better-clouds/issues/389">#389</a>,
 * is later copied into the main framebuffer
 */
public class CompositeRenderTarget {
    public static final RenderPassLayout LAYOUT = RenderPassLayout.simple("Better Clouds Composite", GpuFormat.RGBA16_FLOAT, GpuFormat.D32_FLOAT);
    private static final Vector4f clearColor = new Vector4f(0, 0, 0, 0);
    private static RenderTarget instance = null;

    public static RenderTarget clearInstance() {
        var i = instance();
        assert i.getColorTexture() != null;
        assert i.getDepthTexture() != null;
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(i.getColorTexture(), clearColor, i.getDepthTexture(), 0);
        return i;
    }

    public static RenderTarget instance() {
        var gr = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        if (instance == null) {
            instance = new RenderTarget(BetterCloudsStatic.MODID + ":composite_target", GpuFormat.RGBA16_FLOAT, GpuFormat.D32_FLOAT) {
            };
            instance.createBuffers(gr.width, gr.height);
        }
        if (instance.width != gr.width || instance.height != gr.height) {
            instance.destroyBuffers();
            instance.createBuffers(gr.width, gr.height);
        }
        return instance;
    }

    public static void close() {
        if (instance == null) return;
        instance.destroyBuffers();
        instance = null;
    }
}
