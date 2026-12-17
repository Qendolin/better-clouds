package com.qendolin.betterclouds.config.condition;

public class AlwaysCondition implements PresetCondition {
    @Override
    public boolean shouldApply() {
        return true;
    }
}
