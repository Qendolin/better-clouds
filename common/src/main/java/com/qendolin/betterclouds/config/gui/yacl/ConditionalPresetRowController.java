package com.qendolin.betterclouds.config.gui.yacl;

import com.qendolin.betterclouds.config.gui.CommonGUI;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.ConditionalPreset;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.LANG_KEY_PREFIX;

public class ConditionalPresetRowController implements Controller<ConditionalPreset> {
    public final CommonGUI gui;
    public final ListOptionEntry<ConditionalPreset> entry;
    public final ConditionalPreset conditional;

    public ConditionalPresetRowController(CommonGUI gui, ListOptionEntry<ConditionalPreset> entry) {
        this.gui = gui;
        this.entry = entry;
        this.conditional = entry.pendingValue();
    }

    public CloudPreset preset() {
        return gui.config.findSavedPreset(conditional.presetKey);
    }

    public void select() {
        CloudPreset preset = preset();
        if (preset != null) gui.selectPreset(preset);
    }

    @Override
    public Option<ConditionalPreset> option() {
        return entry;
    }

    @Override
    public Component formatValue() {
        CloudPreset preset = preset();

        var entries = gui.conditionalPresets.options();
        int index = -1;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).pendingValue().equals(conditional)) {
                index = i;
                break;
            }
        }
        int priority = 1;
        for (int i = 1; i <= index; i++) {
            priority += entries.get(i).pendingValue().condition.getClass().equals(entries.get(i - 1).pendingValue().condition.getClass()) ? 0 : 1;
        }

        MutableComponent text = Component.translatable(LANG_KEY_PREFIX + ".entry.conditionalPreset.label.priority", priority);

        if (preset == null) {
            text.append(Component.literal(conditional.presetKey == null ? "" : conditional.presetKey))
                    .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(true));
        } else if (preset.title == null || preset.title.isBlank()) {
            text.append(Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.untitled"))
                    .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(true));
        } else {
            text.append(Component.literal(preset.title));
        }

        if (gui.isSelectedPreset(preset))
            text.append(Component.translatable(LANG_KEY_PREFIX + ".entry.conditionalPreset.label.selected"));
        if (gui.isConflicting(conditional))
            text.append(Component.translatable(LANG_KEY_PREFIX + ".entry.conditionalPreset.label.conflicting"));
        if (preset != null && gui.isPendingDeletion(preset))
            text.withStyle(style -> style.withStrikethrough(true));
        return text;
    }

    public Component formatCondition() {
        return CommonGUI.conditionSummary(conditional.condition);
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
        return new ConditionalPresetRowWidget(this, screen, widgetDimension);
    }
}
