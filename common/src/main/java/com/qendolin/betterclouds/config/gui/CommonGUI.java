package com.qendolin.betterclouds.config.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.qendolin.betterclouds.config.Config;
import com.qendolin.betterclouds.config.condition.*;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.ConditionalPreset;
import com.qendolin.betterclouds.gui.CustomButtonOption;
import com.qendolin.betterclouds.gui.SelectDropdownController;
import com.qendolin.betterclouds.mixin.duck.*;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.BooleanController;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import dev.isxander.yacl3.gui.controllers.string.StringController;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import lombok.Setter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

import static com.qendolin.betterclouds.config.gui.ConfigGUI.*;

public class CommonGUI {
    public final ConfigCategory category;
    public final Option<Integer> selectedPreset;
    public final ListOption<ConditionalPreset> conditionalPresets;

    private final Option<String> presetTitle;
    private final Option<String> description;
    private final ButtonOption removePresetButton;
    private final Option<Integer> conditionType;
    private final LabelOption presetConfigEval;

    private final Config config;
    private final List<CloudPreset> presetsToBeDeleted = new ArrayList<>();
    private final Map<Option<?>, String> conditionDataTypeIds = new IdentityHashMap<>();
    @Setter
    private Runnable conditionVisibilityListener = () -> {
    };

    public CommonGUI(Config defaults, Config config) {
        this.config = config;

        OptionGroup.Builder conditionGroup = OptionGroup.createBuilder()
                .name(groupLabel("condition"))
                .option(LabelOption.createBuilder().line(Component.literal("")).build())
                .option(conditionType = createOption(int.class, "conditionType")
                        .binding(PresetConditions.indexOf(defaults.selectedCondition()),
                                () -> PresetConditions.indexOf(config.selectedCondition()),
                                index -> {
                                    CloudPreset current = config.selectedCloudPreset();
                                    if (!current.editable) return;
                                    List<String> typeIds = PresetConditions.typeIds();
                                    if (index < 0 || index >= typeIds.size()) return;
                                    String typeId = typeIds.get(index);
                                    if (!typeId.equals(PresetConditions.typeId(config.selectedCondition()))) {
                                        config.setSelectedCondition(PresetConditions.create(typeId));
                                    }
                                })
                        .customController(opt -> new SelectDropdownController<>(opt, PresetConditions.typeIds(),
                                (_, id) -> Component.translatable(LANG_KEY_PREFIX + ".entry.conditionType.option." + id)))
                        .listener((opt, _) -> {
                            opt.applyValue();
                            syncPresetOptions();
                            refreshConditionalPresets();
                        })
                        .build());

        for (String typeId : PresetConditions.typeIds()) {
            Optional.ofNullable(PresetConditions.create(typeId).getOptionGUI(config)).ifPresent(option -> {
                conditionDataTypeIds.put(option, typeId);
                conditionGroup.option(option);
            });
        }

        final Component removeButtonRemoveText = Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.remove");
        final Component removeButtonRestoreText = Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.restore");

        category = ConfigCategory.createBuilder()
                .name(categoryLabel("common"))
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("common"))
                        .options(List.of(
                                createOption(boolean.class, "enabled")
                                        .binding(defaults.enabled, () -> config.enabled, val -> config.enabled = val)
                                        .customController(opt -> new BooleanController(opt, val -> Component.translatable(LANG_KEY_PREFIX + ".entry.enabled." + val), false))
                                        .build(),
                                createOption(int.class, "transitionTime")
                                        .binding(defaults.transitionTime, () -> config.transitionTime, val -> config.transitionTime = Math.clamp(val, 0, 200))
                                        .customController(opt -> new IntegerSliderController(opt, 0, 200, 2, ConfigGUI::formatAsSeconds))
                                        .build()
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(groupLabel("activePreset"))
                        .options(List.of(
                                selectedPreset = createOption(int.class, "cloudPreset")
                                        .binding(defaults.selectedPreset, () -> config.selectedPreset, val -> config.selectedPreset = val)
                                        .customController(opt -> new SelectDropdownController<>(opt, config.savedPresets, (_, preset) -> {
                                            boolean deleted = containsPreset(presetsToBeDeleted, preset);
                                            if (preset.title.isBlank()) {
                                                return Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.untitled")
                                                        .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(true).withStrikethrough(deleted));
                                            } else if (!preset.editable) {
                                                return Component.literal(preset.title + " §7(§obuilt-in§r§7)§r");
                                            } else {
                                                return Component.literal(preset.title).withStyle(style -> style.withStrikethrough(deleted));
                                            }
                                        }))
                                        .listener((opt, _) -> {
                                            opt.applyValue();
                                            //noinspection rawtypes
                                            if (opt.controller() instanceof SelectDropdownController select) {
                                                select.updateValues();
                                            }
                                            syncPresetOptions();
                                        })
                                        .build(),
                                presetTitle = presetOption(String.class, "presetTitle", false)
                                        .binding("", () -> config.selectedCloudPreset().title, val -> {
                                            CloudPreset current = config.selectedCloudPreset();
                                            if (current.editable && !isDefaultPreset(current)) {
                                                current.title = val;
                                            }
                                        })
                                        .customController(StringController::new)
                                        .build(),
                                description = presetOption(String.class, "presetDescription", false)
                                        .binding("", () -> config.selectedCloudPreset().description, val -> {
                                            if (config.selectedCloudPreset().editable) {
                                                config.selectedCloudPreset().description = val;
                                                setPresetDescription();
                                            }
                                        })
                                        .customController(StringController::new)
                                        .build(),
                                CustomButtonOption.createBuilder()
                                        .name(() -> Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.copy"))
                                        .action((_, _) -> {
                                            CloudPreset source = config.selectedCloudPreset();
                                            ConditionalPreset sourceConditional = config.conditionalPresetFor(source);
                                            CloudPreset preset = copySavedPreset(source);
                                            config.savedPresets.addFirst(preset);
                                            if (sourceConditional != null) {
                                                PresetCondition condition = sourceConditional.condition == null
                                                        ? new AlwaysCondition()
                                                        : sourceConditional.condition.copy();
                                                config.conditionalPresets.add(new ConditionalPreset(preset.key, condition));
                                            }
                                            selectPreset(preset);
                                            refreshConditionalPresets();
                                        })
                                        .build(),
                                removePresetButton = CustomButtonOption.createBuilder()
                                        .name(() -> containsPreset(presetsToBeDeleted, config.selectedCloudPreset()) ? removeButtonRestoreText : removeButtonRemoveText)
                                        .available(config.savedPresets.size() > 1)
                                        .action((_, option) -> {
                                            CloudPreset current = config.selectedCloudPreset();
                                            if (config.savedPresets.size() <= 1 || !current.editable || isDefaultPreset(current)) {
                                                option.setAvailable(false);
                                                return;
                                            }
                                            if (containsPreset(presetsToBeDeleted, current)) {
                                                presetsToBeDeleted.removeIf(candidate -> candidate == current);
                                            } else {
                                                presetsToBeDeleted.add(current);
                                            }
                                            updateSelectedPresetDropdown();
                                        })
                                        .build(),
                                presetConfigEval = LabelOption.createBuilder().line(Component.literal("")).build()
                        ))
                        .build())
                .group(conditionGroup.build())
                .group(conditionalPresets = ListOption.<ConditionalPreset>createBuilder()
                        .name(groupLabel("conditionalPresets"))
                        .description(OptionDescription.of(groupDescription("conditionalPresets")))
                        .state(StateManager.createSimple(
                                config.conditionalPresets,
                                () -> config.conditionalPresets,
                                p -> config.conditionalPresets = new ArrayList<>(p)
                        ))
                        .initial(this::createConditionalPreset)
                        .listener((option, _) -> {
                            option.applyValue();
                            evaluateLabels();
                        })
                        .customController(entry -> new ConditionalPresetRowController(this, entry))
                        .collapsed(false)
                        .insertEntriesAtEnd(false)
                        .minimumNumberOfEntries(0)
                        .maximumNumberOfEntries(100)
                        .build())
                .build();
        ((ListOptionDuck) conditionalPresets).betterclouds$setForceExpanded(true);
        syncPresetOptions();
    }

    private void evaluateLabels() {
        var preset = config.savedPresets.get(config.selectedPreset);
        presetConfigEval.requestSet(
                config.conditionalPresetFor(preset) != null ?
                        preset.equals(config.preset()) ?
                                Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.active") :
                                Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.inactive") :
                        Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.unused")
        );
    }

    private boolean isConditionOption(Option<?> option) {
        return option == conditionType || conditionDataTypeIds.containsKey(option);
    }

    private boolean isDefaultPreset(CloudPreset preset) {
        return Config.DEFAULT_PRESET_KEY.equals(preset.key);
    }

    private int indexOfPreset(CloudPreset preset) {
        for (int i = 0; i < config.savedPresets.size(); i++) {
            if (config.savedPresets.get(i) == preset) {
                return i;
            }
        }
        return -1;
    }

    private boolean containsPreset(List<CloudPreset> presets, CloudPreset preset) {
        for (CloudPreset candidate : presets) {
            if (candidate == preset) return true;
        }
        return false;
    }

    private CloudPreset copySavedPreset(CloudPreset source) {
        CloudPreset preset = source.copy();
        preset.title = Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.copyOf", source.title).getString();
        preset.markAsCopy();
        preset.key = preset.title;
        return preset;
    }

    private ConditionalPreset createConditionalPreset() {
        CloudPreset source = config.selectedCloudPreset();
        CloudPreset preset = copySavedPreset(source);
        config.savedPresets.addFirst(preset);
        selectPreset(preset);
        return new ConditionalPreset(preset.key, new WeatherCondition(WeatherCondition.WeatherType.CLEAR));
    }

    private void selectPreset(CloudPreset preset) {
        int index = indexOfPreset(preset);
        if (index < 0) return;
        config.selectedPreset = index;
        selectedPreset.requestSet(index);
        updateSelectedPresetDropdown();
        syncPresetOptions();
    }

    public boolean isSelectedPreset(CloudPreset preset) {
        return config.selectedPreset >= 0
                && config.selectedPreset < config.savedPresets.size()
                && config.savedPresets.get(config.selectedPreset) == preset;
    }

    public boolean isPendingDeletion(CloudPreset preset) {
        return containsPreset(presetsToBeDeleted, preset);
    }

    private void updateSelectedPresetDropdown() {
        //noinspection rawtypes
        if (selectedPreset.controller() instanceof SelectDropdownController select) {
            select.updateValues();
        }
    }

    private void refreshConditionalPresets() {
        if (conditionalPresets == null) return;
        conditionalPresets.requestSet(config.conditionalPresets);
        evaluateLabels();
    }

    private void setPresetDescription() {
        if (description == null) return;
        String text = config.selectedCloudPreset().description;
        if (text.isBlank()) {
            text = "Description is empty";
        }
        ((StringControllerDuck) description.controller()).betterclouds$setDescription(
                OptionDescription.of(Component.literal(text)));
    }

    void syncPresetOptions() {
        CloudPreset current = config.selectedCloudPreset();
        boolean editable = current.editable;
        boolean canEditTitle = editable && !isDefaultPreset(current);
        Component controlledMessage = Component.translatable(LANG_KEY_PREFIX + ".message.fieldControlledByCloudPreset");

        for (Option<?> option : PRESET_OPTIONS) {
            if (isConditionOption(option)) continue;
            option.forgetPendingValue();
            boolean available = option == presetTitle ? canEditTitle : editable;
            option.setAvailable(available);
            if (option instanceof ListOption<?> listOption) {
                ((ListOptionDuck) listOption).betterclouds$setCollapsed(false);
                continue;
            }
            ((OptionDuck) option).betterclouds$appendToDescription(
                    OptionDescription.of(!editable ? controlledMessage : Component.literal("")));
        }

        if (presetTitle != null) {
            presetTitle.setAvailable(canEditTitle);
        }

        if (conditionType != null) {
            conditionType.forgetPendingValue();
            conditionType.setAvailable(editable);
            ((OptionDuck) conditionType).betterclouds$appendToDescription(
                    OptionDescription.of(!editable ? controlledMessage : Component.literal("")));
        }
        String currentTypeId = PresetConditions.typeId(config.selectedCondition());
        for (Map.Entry<Option<?>, String> entry : conditionDataTypeIds.entrySet()) {
            Option<?> option = entry.getKey();
            boolean selected = entry.getValue().equals(currentTypeId);
            option.forgetPendingValue();
            option.setAvailable(editable && selected);
            ((OptionDuck) option).betterclouds$setHidden(!selected);
            ((OptionDuck) option).betterclouds$appendToDescription(
                    OptionDescription.of(!editable ? controlledMessage : Component.literal("")));
        }
        conditionVisibilityListener.run();

        if (description != null && description.controller() instanceof StringControllerDuck) {
            setPresetDescription();
        }

        if (removePresetButton != null) {
            removePresetButton.setAvailable(editable && !isDefaultPreset(current) && config.savedPresets.size() > 1);
        }
    }

    public void onSave() {
        if (presetsToBeDeleted.isEmpty()) {
            return;
        }

        Set<String> deletedKeys = new java.util.HashSet<>();
        for (CloudPreset preset : presetsToBeDeleted) {
            if (preset.key != null) deletedKeys.add(preset.key);
        }
        CloudPreset currentPreset = config.savedPresets.isEmpty() ? null : config.selectedCloudPreset();
        config.savedPresets.removeIf(preset -> containsPreset(presetsToBeDeleted, preset));
        config.conditionalPresets.removeIf(conditional -> conditional.presetKey != null && deletedKeys.contains(conditional.presetKey));
        presetsToBeDeleted.clear();
        if (currentPreset != null && !config.savedPresets.isEmpty()) {
            int index = indexOfPreset(currentPreset);
            config.selectedPreset = Math.clamp(Math.max(index, 0), 0, config.savedPresets.size() - 1);
        } else {
            config.selectedPreset = 0;
        }
    }

    private static Component conditionSummary(PresetCondition condition) {
        if (condition instanceof WeatherCondition weather) {
            return Component.translatable(LANG_KEY_PREFIX + ".entry.conditionType.option.weather")
                    .append(": ")
                    .append(weather.weatherType.getDisplayName());
        }
        return Component.translatable(LANG_KEY_PREFIX + ".entry.conditionType.option.always");
    }

    public static class ConditionalPresetRowController implements Controller<ConditionalPreset> {
        private final CommonGUI gui;
        private final ListOptionEntry<ConditionalPreset> entry;
        private final ConditionalPreset conditional;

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
            Component text;
            if (preset == null) {
                text = Component.literal(conditional.presetKey == null ? "" : conditional.presetKey)
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(true));
            } else if (preset.title == null || preset.title.isBlank()) {
                text = Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.untitled")
                        .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(true));
            } else {
                text = Component.literal(preset.title);
            }
            var entries = gui.conditionalPresets.options();
            int index = IntStream.range(0, entries.size()).filter(ind -> entries.get(ind).pendingValue().equals(conditional)).findFirst().orElse(-1);
            AtomicReference<Class<? extends PresetCondition>> last = new AtomicReference<>();
            int priority = IntStream.range(0, index + 1).map(ind -> {
                var currentConditionType = entries.get(ind).pendingValue().condition.getClass();
                return currentConditionType.equals(last.getAndSet(currentConditionType)) ? 0 : 1;
            }).sum();

            text = Component.translatable(LANG_KEY_PREFIX + ".entry.conditionalPresets.position", priority).append(text);
            if (preset != null && gui.isPendingDeletion(preset)) {
                text = text.copy().withStyle(style -> style.withStrikethrough(true));
            }
            return text;
        }

        public Component formatCondition() {
            return conditionSummary(conditional.condition);
        }

        @Override
        public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
            return new ConditionalPresetRowWidget(this, screen, widgetDimension);
        }
    }

    public static class ConditionalPresetRowWidget extends ControllerWidget<ConditionalPresetRowController> {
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
            CloudPreset preset = control.preset();
            boolean selected = preset != null && control.gui.isSelectedPreset(preset);
            if (selected) drawRainbowGradient(context, dim.x(), dim.y(), dim.xLimit(), dim.yLimit());
            else drawButtonRect(context, dim.x(), dim.y(), dim.xLimit(), dim.yLimit(), hovered || focused, available);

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
}
