package com.qendolin.betterclouds.config.preset;

import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public abstract class AbstractPresetConfig {
    @SerialEntry
    public String title = "Default";
    @SerialEntry
    public String description = "";

    @SerialEntry
    public boolean editable = true;

    public AbstractPresetConfig() {
    }

    public AbstractPresetConfig(AbstractPresetConfig other) {
        this.title = other.title;
        this.description = other.description;
        this.editable = other.editable;
    }

    public void markAsCopy() {
        editable = true;
    }
}
