package com.mojang.renderpearl.backend.opengl;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;

/**
 * Wraps an OpenGL texture that is owned by another mod (e.g. Distant Horizons' native
 * depth texture) so that it can be sampled through the renderpearl API.<br>
 * <br>
 * This class lives in the renderpearl OpenGL package because {@link GlTexture} is no
 * longer public. See {@link com.qendolin.betterclouds.rendering.TextureWrapper}.
 */
public class BorrowedGlTexture extends GlTexture {

    public BorrowedGlTexture(int id, int width, int height) {
        this(GpuTexture.USAGE_TEXTURE_BINDING, "lod_depth", GpuFormat.D24_UNORM_S8_UINT, id, width, height);
    }

    public BorrowedGlTexture(int usage, String label, GpuFormat format, int id, int width, int height) {
        super(
                (GlDevice) RenderSystem.getDevice(),
                usage,
                label,
                format,
                width,
                height,
                1,
                1,
                id,
                ((GlDevice) RenderSystem.getDevice()).frameBufferCache()
        );
    }

    @Override
    public void close() {
        // don't close texture owned by another mod
    }
}
