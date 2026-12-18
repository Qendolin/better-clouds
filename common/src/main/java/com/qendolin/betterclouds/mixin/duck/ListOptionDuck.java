package com.qendolin.betterclouds.mixin.duck;

import dev.isxander.yacl3.api.ListOptionEntry;

import java.util.function.Consumer;
import java.util.function.Predicate;

public interface ListOptionDuck {
    void betterclouds$setCollapsed(boolean collapsed);

    void betterclouds$setForceExpanded(boolean forceExpanded);

    boolean betterclouds$forceExpanded();

    void betterclouds$setRemoveHandler(Predicate<ListOptionEntry<?>> canRemove, Consumer<ListOptionEntry<?>> onRemove);

    boolean betterclouds$canRemove(ListOptionEntry<?> entry);
}
