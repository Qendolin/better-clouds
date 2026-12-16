package com.qendolin.betterclouds.config.preset;

import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;
import org.jetbrains.annotations.Nullable;

@EqualsAndHashCode
public abstract class AbstractPresetConfig {
    @SerialEntry
    public String title = "Default";
    @SerialEntry
    @Nullable
    public String key = null;
    @SerialEntry
    public String description = "";

    @SerialEntry
    public boolean editable = true;

    public AbstractPresetConfig() {
    }

    public AbstractPresetConfig(AbstractPresetConfig other) {
        this.title = other.title;
        this.key = other.key;
        this.description = other.description;
        this.editable = other.editable;
    }

    public void markAsCopy() {
        editable = true;
        key = null;
    }
}
