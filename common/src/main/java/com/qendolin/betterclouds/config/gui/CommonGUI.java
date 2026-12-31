package com.qendolin.betterclouds.config.gui;

import com.qendolin.betterclouds.config.ActiveConfig;
import com.qendolin.betterclouds.config.ConfigV2;
import com.qendolin.betterclouds.config.condition.*;
import com.qendolin.betterclouds.config.gui.yacl.ConditionalPresetRowController;
import com.qendolin.betterclouds.config.preset.CloudPreset;
import com.qendolin.betterclouds.config.preset.ConditionalPreset;
import com.qendolin.betterclouds.gui.CustomButtonOption;
import com.qendolin.betterclouds.gui.SelectDropdownController;
import com.qendolin.betterclouds.mixin.duck.*;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.gui.controllers.BooleanController;
import dev.isxander.yacl3.gui.controllers.slider.IntegerSliderController;
import dev.isxander.yacl3.gui.controllers.string.StringController;
import lombok.Setter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.*;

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
    private final LabelOption conditionConfigEval;

    public final ConfigV2 config;
    private final List<CloudPreset> presetsToBeDeleted = new ArrayList<>();
    private final Map<Option<?>, String> conditionDataTypeIds = new IdentityHashMap<>();
    private ConditionalConflict currentConflict;
    private CloudPreset duplicateTitlePreset;
    private String duplicateTitle;
    @Setter
    private Runnable conditionVisibilityListener = () -> {
    };

    public CommonGUI(ConfigV2 defaults, ConfigV2 config) {
        this.config = config;

        OptionGroup.Builder conditionGroup = OptionGroup.createBuilder()
                .name(groupLabel("condition"))
                .option(conditionConfigEval = LabelOption.createBuilder().line(Component.literal("")).build())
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
            Option<?> option = PresetConditions.create(typeId).getOptionGUI(config);
            if (option == null) continue;

            conditionDataTypeIds.put(option, typeId);
            option.addEventListener((_, _) -> evaluateLabels());
            conditionGroup.option(option);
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
                                        .build(),
                                createOption(int.class, "transitionCooldown")
                                        .binding(defaults.transitionCooldown, () -> config.transitionCooldown, val -> config.transitionCooldown = Math.clamp(val, 0, 6000))
                                        .customController(opt -> new IntegerSliderController(opt, 0, 2000, 2, ConfigGUI::formatAsSeconds))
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
                                                return Component.literal(preset.title).append(Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.built-in"));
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
                                            if (!current.editable || val == null) return;
                                            if (hasDuplicateTitle(current, val)) {
                                                duplicateTitlePreset = current;
                                                duplicateTitle = val;
                                                evaluateLabels();
                                                return;
                                            }
                                            duplicateTitlePreset = null;
                                            duplicateTitle = null;
                                            String oldTitle = current.title;
                                            current.title = val;
                                            if (oldTitle != null && !oldTitle.equals(val)) {
                                                for (ConditionalPreset conditional : config.conditionalPresets) {
                                                    if (oldTitle.equals(conditional.presetKey)) {
                                                        conditional.presetKey = val;
                                                    }
                                                }
                                            }
                                            evaluateLabels();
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
                                            CloudPreset preset = duplicateSavedPreset(source);
                                            config.savedPresets.addFirst(preset);
                                            if (sourceConditional != null) {
                                                PresetCondition condition = sourceConditional.condition == null
                                                        ? new AlwaysCondition()
                                                        : sourceConditional.condition.copy();
                                                config.conditionalPresets.add(new ConditionalPreset(preset.title, condition));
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
                                            if (config.savedPresets.size() <= 1 || !current.editable) {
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
        evaluateLabels();
    }

    private static PresetCondition conditionOf(ConditionalPreset conditional) {
        return conditional.condition == null ? new AlwaysCondition() : conditional.condition;
    }

    private void evaluateLabels() {
        var preset = config.savedPresets.get(config.selectedPreset);
        if (presetConfigEval != null) {
            ((SetOverrideDuck) presetConfigEval).betterclouds$applyOverride();
            if (preset == duplicateTitlePreset && duplicateTitle != null) {
                presetConfigEval.requestSet(Component.translatable(
                        LANG_KEY_PREFIX + ".entry.cloudPreset.label.duplicateTitle",
                        duplicateTitle
                ));
            } else if (Minecraft.getInstance().level != null) {
                presetConfigEval.requestSet(
                        config.conditionalPresetFor(preset) != null ?
                                preset.equals(ActiveConfig.preset()) ?
                                        Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.active") :
                                        Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.inactive") :
                                Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.unused")
                );
            } else {
                presetConfigEval.requestSet(config.conditionalPresetFor(preset) != null ?
                        Component.literal("") :
                        Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.label.unused")
                );
            }
        }

        if (conditionConfigEval != null) {
            ((SetOverrideDuck) conditionConfigEval).betterclouds$applyOverride();
            currentConflict = findConflict();
            MutableComponent text;
            if (currentConflict != null) {
                text = Component.translatable(
                        LANG_KEY_PREFIX + ".entry.conditionalPreset.label.conflict",
                        presetDisplayName(currentConflict.first()),
                        presetDisplayName(currentConflict.second()),
                        presetDisplayName(currentConflict.neverApplied())
                );
            } else {
                text = Component.translatable(LANG_KEY_PREFIX + ".entry.conditionalPreset.label.valid");
            }
            ConditionalPreset conditional = config.findConditionalPreset(preset.title);
            if (conditional != null && !(conditional.condition instanceof AlwaysCondition)) {
                text.append(Component.translatable(LANG_KEY_PREFIX + ".entry.conditionalPreset.label.conditionalMessage"));
            }

            conditionConfigEval.requestSet(text);
        }
    }

    /**
     * a conflict exists if:
     * two conditions are equal (class and data is the same)
     * a condition has a lower priority than an always condition
     */
    private ConditionalConflict findConflict() {
        List<ConditionalPreset> conditionals = config.conditionalPresets;
        int alwaysIndex = -1;
        for (int i = 0; i < conditionals.size(); i++) {
            ConditionalPreset current = conditionals.get(i);
            PresetCondition currentCondition = conditionOf(current);
            for (int j = 0; j < i; j++) {
                if (conditionOf(conditionals.get(j)).equals(currentCondition)) {
                    return new ConditionalConflict(conditionals.get(j), current, current);
                }
            }
            if (alwaysIndex >= 0) {
                return new ConditionalConflict(conditionals.get(alwaysIndex), current, current);
            }
            if (currentCondition instanceof AlwaysCondition) {
                alwaysIndex = i;
            }
        }
        return null;
    }

    private String presetDisplayName(ConditionalPreset conditional) {
        CloudPreset preset = config.findSavedPreset(conditional.presetKey);
        if (preset == null) {
            return conditional.presetKey == null
                    ? Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.untitled").getString()
                    : conditional.presetKey;
        }
        if (preset.title == null || preset.title.isBlank()) {
            return Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.untitled").getString();
        }
        return preset.title;
    }

    public boolean isConflicting(ConditionalPreset conditional) {
        return currentConflict != null
                && (currentConflict.first() == conditional || currentConflict.second() == conditional);
    }

    private boolean isConditionOption(Option<?> option) {
        return option == conditionType || conditionDataTypeIds.containsKey(option);
    }

    private boolean hasDuplicateTitle(CloudPreset preset, String title) {
        for (CloudPreset candidate : config.savedPresets) {
            if (candidate == preset) continue;
            if (title.equals(candidate.title)) return true;
        }
        return false;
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

    private CloudPreset duplicateSavedPreset(CloudPreset source) {
        CloudPreset preset = source.copy();
        preset.title = Component.translatable(LANG_KEY_PREFIX + ".entry.cloudPreset.copyOf", source.title).getString();
        preset.markAsCopy();
        return preset;
    }

    private ConditionalPreset createConditionalPreset() {
        CloudPreset preset = config.selectedCloudPreset().copy();
        selectPreset(preset);
        return Optional.ofNullable(config.findConditionalPreset(preset.title)).orElseGet(() -> new ConditionalPreset(preset.title, new AlwaysCondition()));
    }

    public void selectPreset(CloudPreset preset) {
        int index = indexOfPreset(preset);
        if (index < 0) return;
        config.selectedPreset = index;
        selectedPreset.requestSet(index);
        updateSelectedPresetDropdown();
        syncPresetOptions();
    }

    public boolean isSelectedPreset(CloudPreset preset) {
        return preset != null && config.selectedPreset >= 0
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
        if (current != duplicateTitlePreset) {
            duplicateTitlePreset = null;
            duplicateTitle = null;
        }
        boolean editable = current.editable;
        Component controlledMessage = Component.translatable(LANG_KEY_PREFIX + ".message.fieldControlledByCloudPreset");

        for (Option<?> option : PRESET_OPTIONS) {
            if (isConditionOption(option)) continue;
            option.forgetPendingValue();
            option.setAvailable(editable);
            if (option instanceof ListOption<?> listOption) {
                ((ListOptionDuck) listOption).betterclouds$setCollapsed(false);
                continue;
            }
            ((OptionDuck) option).betterclouds$appendToDescription(
                    OptionDescription.of(!editable ? controlledMessage : Component.literal("")));
        }

        if (presetTitle != null) {
            presetTitle.setAvailable(editable);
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
            removePresetButton.setAvailable(editable && config.savedPresets.size() > 1);
        }
        evaluateLabels();
    }

    public void onSave() {
        if (presetsToBeDeleted.isEmpty()) {
            return;
        }

        Set<String> deletedTitles = new java.util.HashSet<>();
        for (CloudPreset preset : presetsToBeDeleted) {
            if (preset.title != null) deletedTitles.add(preset.title);
        }
        CloudPreset currentPreset = config.savedPresets.isEmpty() ? null : config.selectedCloudPreset();
        config.savedPresets.removeIf(preset -> containsPreset(presetsToBeDeleted, preset));
        config.conditionalPresets.removeIf(conditional -> conditional.presetKey != null && deletedTitles.contains(conditional.presetKey));
        presetsToBeDeleted.clear();
        if (currentPreset != null && !config.savedPresets.isEmpty()) {
            int index = indexOfPreset(currentPreset);
            config.selectedPreset = Math.clamp(Math.max(index, 0), 0, config.savedPresets.size() - 1);
        } else {
            config.selectedPreset = 0;
        }
    }

    private record ConditionalConflict(ConditionalPreset first, ConditionalPreset second,
                                       ConditionalPreset neverApplied) {
    }
}
