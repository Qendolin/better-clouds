package com.qendolin.betterclouds.config.condition;

@FunctionalInterface
public interface PresetCondition {
    boolean shouldApply();
}
