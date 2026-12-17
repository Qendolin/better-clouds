package com.qendolin.betterclouds.config.condition;

@FunctionalInterface
public interface PresetCondition {
    PresetCondition ALWAYS = () -> true;
    boolean shouldApply();
}
