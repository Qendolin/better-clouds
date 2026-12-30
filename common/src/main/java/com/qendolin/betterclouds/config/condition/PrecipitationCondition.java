package com.qendolin.betterclouds.config.condition;

import com.qendolin.betterclouds.config.ConfigV2;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.gui.controllers.BooleanController;
import lombok.EqualsAndHashCode;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

@EqualsAndHashCode
public class PrecipitationCondition implements PresetCondition {
    public boolean hasPrecipitation;

    public PrecipitationCondition() {
        this(false);
    }

    public PrecipitationCondition(boolean hasPrecipitation) {
        this.hasPrecipitation = hasPrecipitation;
    }

    @Override
    public boolean shouldApply() {
        var level = Minecraft.getInstance().level;
        if (level == null) return false;
        var ce = Minecraft.getInstance().getCameraEntity();
        if (ce == null) return false;
        return hasPrecipitation == level.getBiome(ce.blockPosition()).value().hasPrecipitation();
    }

    @Override
    public PresetCondition copy() {
        return new PrecipitationCondition(hasPrecipitation);
    }

    @Override
    public Option<?> getOptionGUI(ConfigV2 config) {
        return Option.<Boolean>createBuilder()
                .name(Component.translatable("betterclouds.config.entry.conditionData.precipitation"))
                .description(OptionDescription.of(
                        Component.translatable("betterclouds.config.entry.conditionData.precipitation.description")))
                .binding(
                        false,
                        () -> {
                            PresetCondition condition = config.selectedCondition();
                            return condition instanceof PrecipitationCondition precipitation && precipitation.hasPrecipitation;
                        },
                        hasPrecipitation -> {
                            if (!config.selectedCloudPreset().editable) return;
                            PresetCondition condition = config.selectedCondition();
                            if (condition instanceof PrecipitationCondition precipitation) {
                                precipitation.hasPrecipitation = hasPrecipitation;
                            } else {
                                config.setSelectedCondition(new PrecipitationCondition(hasPrecipitation));
                            }
                        })
                .customController(BooleanController::new)
                .addListener((option, _) -> option.applyValue())
                .build();
    }

    @Override
    public Component summary() {
        return Component.translatable("betterclouds.config.entry.conditionData.precipitation.option." + (hasPrecipitation ? "on" : "off"));
    }
}
