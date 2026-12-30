package com.qendolin.betterclouds.gui;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.ControllerBuilder;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.*;

public class YACL36OptionBuilderImpl<T> implements YACLOptionBuilder<T> {

    private final Option.Builder<T> delegate;

    private boolean instant;
    private Binding<T> binding;
    private Function<Binding<T>, Binding<T>> bindingDecorator = Function.identity();
    private Consumer<Option<T>> onBuild = option -> {
    };

    public YACL36OptionBuilderImpl(Option.Builder<T> delegate) {
        this.delegate = delegate;
    }

    @Override
    public YACLOptionBuilder<T> name(@NotNull Component name) {
        delegate.name(name);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> customController(@NotNull Function<Option<T>, Controller<T>> control) {
        delegate.customController(control);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> available(boolean available) {
        delegate.available(available);
        return this;
    }

    @Override
    public Option<T> build() {
        Binding<T> effectiveBinding = binding == null ? null : bindingDecorator.apply(binding);
        if (instant) {
            if (effectiveBinding == null) {
                throw new IllegalStateException("Cannot build option with instant when binding is not set");
            }

            delegate.stateManager(StateManager.createInstant(effectiveBinding));
        } else {
            delegate.stateManager(StateManager.createSimple(effectiveBinding));
        }
        Option<T> option = delegate.build();
        onBuild.accept(option);
        return option;
    }

    @Override
    public YACLOptionBuilder<T> onBuild(@NotNull Consumer<Option<T>> onBuild) {
        this.onBuild = this.onBuild.andThen(onBuild);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> description(@NotNull OptionDescription description) {
        delegate.description(description);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> listeners(@NotNull Collection<BiConsumer<Option<T>, T>> listeners) {
        delegate.addListeners(listeners.stream()
                .map(listener ->
                        (OptionEventListener<T>) (opt, event) ->
                                listener.accept(opt, opt.pendingValue())
                ).toList()
        );
        return this;
    }

    @Override
    public YACLOptionBuilder<T> description(@NotNull Function<T, OptionDescription> tOptionDescriptionFunction) {
        delegate.description(tOptionDescriptionFunction);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> binding(@NotNull Binding<T> binding) {
        this.binding = binding;
        return this;
    }

    @Override
    public YACLOptionBuilder<T> listener(@NotNull BiConsumer<Option<T>, T> listener) {
        delegate.addListener((opt, event) -> listener.accept(opt, opt.pendingValue()));
        return this;
    }

    @Override
    public YACLOptionBuilder<T> controller(@NotNull Function<Option<T>, ControllerBuilder<T>> controllerBuilder) {
        delegate.controller(controllerBuilder);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> binding(@NotNull T def, @NotNull Supplier<@NotNull T> getter, @NotNull Consumer<@NotNull T> setter) {
        binding(Binding.generic(def, getter, setter));
        return this;
    }

    @Override
    public YACLOptionBuilder<T> decorateBinding(UnaryOperator<Binding<T>> decorator) {
        this.bindingDecorator = this.bindingDecorator.andThen(decorator);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> flag(@NotNull OptionFlag... flag) {
        delegate.flag(flag);
        return this;
    }

    @Override
    public YACLOptionBuilder<T> instant(boolean instant) {
        this.instant = instant;
        return this;
    }
}