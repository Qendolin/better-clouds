package com.qendolin.betterclouds.rendering.blaze3d;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.qendolin.betterclouds.BetterCloudsStatic;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.function.Consumer;

public class AutoResizableBuffer implements AutoCloseable {
    private final String name;
    private final int usage;
    private ByteBuffer buffer;
    private GpuBuffer gpuBuffer;
    private int lastCapacity;

    public AutoResizableBuffer(String name, int usage) {
        this.name = BetterCloudsStatic.MODID + ":" + name;
        this.usage = usage | GpuBuffer.USAGE_COPY_DST;
    }

    public GpuBuffer gpuBuffer() {
        return gpuBuffer;
    }

    public void write(Consumer<ByteBuffer> bufferFiller, int capacity) {
        if (capacity == lastCapacity) {
            buffer.clear();
            bufferFiller.accept(buffer);
            buffer.flip();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), buffer);
        } else {
            close();
            buffer = ByteBuffer.allocateDirect(capacity).order(ByteOrder.nativeOrder());
            bufferFiller.accept(buffer);
            buffer.flip();
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> name, usage, capacity);
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), buffer);
            lastCapacity = capacity;
            BetterCloudsStatic.getLogger().debug("Buffer {} resized to {}", this.name, capacity);
        }
    }

    public long size() {
        return gpuBuffer != null ? gpuBuffer.size() : 0;
    }

    @Override
    public void close() {
        if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
            lastCapacity = 0;
        }
    }
}
