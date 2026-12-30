package com.qendolin.betterclouds.config.gui.yacl;

import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class ConditionalPresetRowWidget extends ControllerWidget<ConditionalPresetRowController> {
    public ConditionalPresetRowWidget(ConditionalPresetRowController control, YACLScreen screen, Dimension<Integer> dim) {
        super(control, screen, dim);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        hovered = isMouseOver(mouseX, mouseY);
        Dimension<Integer> dim = getDimension();
        boolean available = isAvailable();
        boolean selected = control.gui.isSelectedPreset(control.preset());
        boolean conflicting = control.gui.isConflicting(control.conditional);
        if (conflicting) context.fill(dim.x(), dim.y(), dim.xLimit(), dim.yLimit(), 0x80FF8C00);
        if (selected) context.fill(dim.x(), dim.y(), dim.xLimit(), dim.yLimit(), 0x8099CCFF);
        if (!conflicting && !selected) drawButtonRect(context, dim.x(), dim.y(), dim.xLimit(), dim.yLimit(), hovered || focused, available);

        Component title = control.formatValue();
        Component condition = control.formatCondition();
        int conditionWidth = textRenderer.width(condition);
        int availableTitleWidth = Math.max(0, dim.width() - getXPadding() * 3 - conditionWidth);
        String shortenedTitle = GuiUtils.shortenString(title.getString(), textRenderer, availableTitleWidth, "...");
        Component renderedTitle = Component.literal(shortenedTitle).setStyle(title.getStyle());
        int textY = getTextY();
        context.text(textRenderer, renderedTitle, dim.x() + getXPadding(), textY, getValueColor());
        int conditionX = dim.xLimit() - getXPadding() - conditionWidth;
        if (conditionX > dim.x() + getXPadding() + textRenderer.width(renderedTitle) + 4) {
            context.text(textRenderer, condition, conditionX, textY, available ? 0xFFAAAAAA : 0xFF888888);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT
                || !isAvailable()
                || !isMouseOver(event.x(), event.y())) {
            return false;
        }
        playDownSound();
        control.select();
        return true;
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if (!isFocused()) return false;
        return switch (event.key()) {
            case InputConstants.KEY_RETURN, InputConstants.KEY_SPACE, InputConstants.KEY_NUMPADENTER -> {
                control.select();
                yield true;
            }
            default -> false;
        };
    }

    @Override
    protected int getHoveredControlWidth() {
        return 0;
    }

    @Override
    public boolean matchesSearch(String query) {
        return control.formatValue().getString().toLowerCase().contains(query.toLowerCase())
                || control.formatCondition().getString().toLowerCase().contains(query.toLowerCase());
    }
}
