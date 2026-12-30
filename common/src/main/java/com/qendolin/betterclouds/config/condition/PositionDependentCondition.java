package com.qendolin.betterclouds.config.condition;

public interface PositionDependentCondition {
    boolean shouldApply(int x, int y, int z);
}
