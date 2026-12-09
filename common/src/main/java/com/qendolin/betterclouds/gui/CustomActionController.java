package com.qendolin.betterclouds.gui;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ActionController;
import net.minecraft.network.chat.CommonComponents;

public class CustomActionController extends ActionController {
    public CustomActionController(ButtonOption option) {
        super(option, CommonComponents.EMPTY);
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
        return new ActionControllerElement(this, screen, widgetDimension);
    }
}
