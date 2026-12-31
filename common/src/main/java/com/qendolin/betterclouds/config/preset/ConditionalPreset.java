package com.qendolin.betterclouds.config.preset;

import com.qendolin.betterclouds.config.condition.AlwaysCondition;
import com.qendolin.betterclouds.config.condition.PresetCondition;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class ConditionalPreset {
    @SerialEntry
    public String presetKey;
    @SerialEntry
    public PresetCondition condition = new AlwaysCondition();

    public ConditionalPreset() {
    }

    public ConditionalPreset(String presetKey, PresetCondition condition) {
        this.presetKey = presetKey;
        this.condition = condition;
    }

    public ConditionalPreset copy() {
        return new ConditionalPreset(presetKey, condition == null ? new AlwaysCondition() : condition.copy());
    }
}
