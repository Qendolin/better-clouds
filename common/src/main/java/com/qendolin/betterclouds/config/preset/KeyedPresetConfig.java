package com.qendolin.betterclouds.config.preset;

import org.jetbrains.annotations.Nullable;

public interface KeyedPresetConfig {
    @Nullable
    String getKey();

    void setKey(@Nullable String key);
}
