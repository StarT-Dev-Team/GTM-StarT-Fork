package com.gregtechceu.gtceu.integration.xei.widgets;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.CWURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.WidgetUtils;
import com.gregtechceu.gtceu.api.recipe.*;
import com.gregtechceu.gtceu.api.recipe.chance.boost.ChanceBoostFunction;
import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.recipe.loot.LootTableOutputs;
import com.gregtechceu.gtceu.api.recipe.ui.GTRecipeTypeUI;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.lang.LangHandler;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLLoader;

import com.google.common.collect.Table;
import com.google.common.collect.Tables;
import dev.vfyjxf.taffy.style.TaffyPosition;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import lombok.AccessLevel;
import lombok.Getter;
import org.apache.commons.lang3.mutable.MutableInt;
import org.lwjgl.glfw.GLFW;

import java.util.*;
import java.util.regex.Pattern;

import static com.gregtechceu.gtceu.api.GTValues.*;

public class GTRecipeWidget extends UIElement {

    public static final String RECIPE_CONTENT_GROUP_ID = "recipeContentGroup";
    public static final Pattern RECIPE_CONTENT_GROUP_ID_REGEX = Pattern.compile("^recipeContentGroup$");

    public static final int LINE_HEIGHT = 10;

    @Getter
    private final int xOffset;
    protected final GTRecipe recipe;
    private Label recipeDurationText = null;
    private Label recipeTotalEUText = null;
    private Label recipeVoltageText = null;
    @Getter
    private final int minTier;
    @Getter
    private int tier;
    private int yOffset;
    @Getter
    private OverclockingLogic ocLogic = OverclockingLogic.NON_PERFECT_OVERCLOCK;
    protected Button voltageTextWidget;
    @Getter(AccessLevel.PROTECTED)
    private int voltageTextY;
    private boolean perfectOC = false;
    private final List<UIElement> dataInfoWidgets = new ArrayList<>();
    @Getter
    private final int widgetWidth;
    @Getter
    private final int widgetHeight;

    public GTRecipeWidget(GTRecipe recipe) {
        var jeiSize = recipe.recipeType.getRecipeUI().getJEISize();
        this.widgetWidth = jeiSize.width;
        this.widgetHeight = jeiSize.height;
        this.recipe = recipe;
        this.xOffset = getXOffset(recipe);
        var offset = this.xOffset;
        layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(offset).top(0).width(jeiSize.width)
                .height(jeiSize.height));
        this.minTier = RecipeHelper.getRecipeEUtTier(recipe);
        setRecipeWidget();
        setTierToMin();
        initializeRecipeTextWidget();
        addButtons();
    }

    public static ModularUI createModularUI(GTRecipe recipe) {
        return GTXEIUI.of(recipe.recipeType.getRecipeUI().createWidget(recipe));
    }

    public static Label createLabel(int x, int y, Component text) {
        return createLabel(x, y, text, -1, true);
    }

    public static Label createLabel(int x, int y, Component text, int color, boolean shadow) {
        var label = new Label();
        label.setText(text);
        label.textStyle(style -> style.textColor(color).textShadow(shadow).adaptiveWidth(true).adaptiveHeight(true));
        label.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(x).top(y));
        return label;
    }

    public static Label createLabel(int x, int y, String text) {
        return createLabel(x, y, Component.literal(text));
    }

    public static void setTooltips(UIElement element, List<Component> tooltips) {
        element.style(style -> style.tooltips(tooltips.toArray(Component[]::new)));
    }

    private static int getXOffset(GTRecipe recipe) {
        if (recipe.recipeType.getRecipeUI().getOriginalWidth() != recipe.recipeType.getRecipeUI().getJEISize().width) {
            return (recipe.recipeType.getRecipeUI().getJEISize().width -
                    recipe.recipeType.getRecipeUI().getOriginalWidth()) / 2;
        }

        return 0;
    }

    @SuppressWarnings("UnstableApiUsage")
    private void setRecipeWidget() {
        var storages = Tables.newCustomTable(new EnumMap<>(IO.class), LinkedHashMap<RecipeCapability<?>, Object>::new);
        var contents = Tables.newCustomTable(new EnumMap<>(IO.class),
                LinkedHashMap<RecipeCapability<?>, List<Content>>::new);
        collectStorage(storages, contents, recipe);

        var recipeUI = recipe.recipeType.getRecipeUI();
        var group = recipeUI.createUITemplate(GTRecipeTypeUI.XEI_PROGRESS, storages, recipe.data.copy(),
                recipe.conditions);
        addSlots(contents, group, recipe);

        var templateHeight = recipeUI.getJEISize().height - recipeUI.getPropertyHeightShift() - 5;

        // Ensure any previous instances of the widget are removed first. This applies when changing the recipe
        // preview's voltage tier, as this recipe widget stays the same while its contents are updated.
        group.setId(RECIPE_CONTENT_GROUP_ID);
        group.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(0).top(0));
        selectId(RECIPE_CONTENT_GROUP_ID).toList().forEach(this::removeChild);

        addChild(group);

        EnergyStack EUt = RecipeHelper.getRealEUt(recipe);
        int yOffset = 5 + templateHeight;
        this.yOffset = yOffset;
        yOffset += !EUt.isEmpty() ? 21 : 0;
        if (recipe.data.getBoolean("duration_is_total_cwu")) {
            yOffset -= 10;
        }

        /// add text based on i/o's
        MutableInt yOff = new MutableInt(yOffset);
        for (var capability : recipe.inputs.entrySet()) {
            capability.getKey().addXEIInfo(group, xOffset, recipe, capability.getValue(), false, true, yOff, minTier,
                    tier);
        }
        for (var capability : recipe.tickInputs.entrySet()) {
            capability.getKey().addXEIInfo(group, xOffset, recipe, capability.getValue(), true, true, yOff, minTier,
                    tier);
        }
        for (var capability : recipe.outputs.entrySet()) {
            capability.getKey().addXEIInfo(group, xOffset, recipe, capability.getValue(), false, false, yOff, minTier,
                    tier);
        }
        for (var capability : recipe.tickOutputs.entrySet()) {
            capability.getKey().addXEIInfo(group, xOffset, recipe, capability.getValue(), true, false, yOff, minTier,
                    tier);
        }

        dataInfoWidgets.forEach(this::removeChild);
        dataInfoWidgets.clear();

        for (RecipeCondition<?> condition : recipe.conditions) {
            if (condition.getTooltips() != null && condition.isXeiVisible()) {
                var label = createLabel(3 - xOffset, yOffset += LINE_HEIGHT, condition.getTooltips().getString());
                addChild(label);
                dataInfoWidgets.add(label);
            }

            var widget = condition.createCustomXeiWidget(this, recipe);
            if (widget != null) {
                addChild(widget);
                dataInfoWidgets.add(widget);
            }
        }

        var dataInfoConfiguration = new GTRecipeType.CustomDataInfoConfiguration(recipe);

        for (var dataInfoBuilder : recipe.recipeType.getDataInfos()) {
            var dataInfo = dataInfoBuilder.apply(dataInfoConfiguration);
            var widget = createLabel(3 - xOffset, yOffset += LINE_HEIGHT, dataInfo.label());

            if (dataInfo.consumer() != null) dataInfo.consumer().accept(widget, this);

            addChild(widget);
            dataInfoWidgets.add(widget);
        }

        recipe.recipeType.getRecipeUI().appendJEIUI(recipe, this);
    }

    private void initializeRecipeTextWidget() {
        String tierText = GTValues.VNF[tier];
        int textsY = yOffset - 10;
        int duration = recipe.duration;
        var EUt = RecipeHelper.getRealEUtWithIO(recipe);
        var minVoltageTier = GTUtil.getTierByVoltage(EUt.voltage());
        float minAmperage = (float) EUt.getTotalEU() / GTValues.V[minVoltageTier];

        if (!recipe.data.getBoolean("hide_duration")) {
            textsY += 10;

            var durationComponent = Component.translatable(
                    LayeredRecipeHelper.hasLayeredSteps(recipe) ? "gtceu.recipe.total_duration" :
                            "gtceu.recipe.duration",
                    FormattingUtil.formatDurationShort(duration, Long.MAX_VALUE));

            if (ConfigHolder.INSTANCE.client.compactFormatting) {
                recipeDurationText = createLabel(3 - xOffset, textsY, durationComponent);
            } else {
                recipeDurationText = createLabel(3 - xOffset, textsY,
                        durationComponent.withStyle(ChatFormatting.UNDERLINE));
                recipeDurationText.getTextStyle().textColor(-1).textShadow(true);
                setTooltips(recipeDurationText, FormattingUtil.formatDurationLongParts(duration));
            }

            addChild(recipeDurationText);
        }

        if (EUt.voltage() > 0) {
            long euTotal = EUt.getTotalEU();
            long euTotalDuration = EUt.getTotalEU() * duration;

            textsY += 10;

            if (recipe.data.getBoolean("duration_is_total_cwu") &&
                    recipe.tickInputs.containsKey(CWURecipeCapability.CAP)) {
                int minimumCWUt = Math.max(recipe.tickInputs.get(CWURecipeCapability.CAP).stream()
                        .map(Content::getContent).mapToInt(CWURecipeCapability.CAP::of).sum(), 1);

                recipeTotalEUText = createLabel(3 - xOffset, textsY,
                        Component.translatable("gtceu.recipe.max_eu",
                                FormattingUtil.formatNumberReadable(euTotalDuration / minimumCWUt))
                                .withStyle(ChatFormatting.UNDERLINE));
                setTooltips(recipeTotalEUText, List.of(Component.translatable("gtceu.recipe.eu.pure",
                        FormattingUtil.formatNumbers(euTotalDuration / minimumCWUt))));

                addChild(recipeTotalEUText);
                textsY += 10;
            } else {
                recipeTotalEUText = createLabel(3 - xOffset, textsY,
                        Component.translatable("gtceu.recipe.total",
                                FormattingUtil.formatNumberReadable(euTotalDuration))
                                .withStyle(ChatFormatting.UNDERLINE));
                setTooltips(recipeTotalEUText, List.of(Component.translatable("gtceu.recipe.eu.pure",
                        FormattingUtil.formatNumbers(euTotalDuration))));

                addChild(recipeTotalEUText);
                textsY += 10;
            }

            Component text = Component.translatable(EUt.isInput() ? "gtceu.recipe.eu" : "gtceu.recipe.eu_inverted",
                    FormattingUtil.formatNumberReadable(euTotal))
                    .withStyle(ChatFormatting.UNDERLINE);

            List<Component> texts = new ArrayList<>();

            if (euTotal > 1000) texts.add(Component.translatable("gtceu.recipe.eu.total",
                    FormattingUtil.formatNumbers(euTotal)));

            texts.add(Component.translatable("gtceu.recipe.eu.amp_notation",
                    FormattingUtil.formatNumber2Places(minAmperage), GTValues.VNF[minVoltageTier]));

            recipeVoltageText = createLabel(3 - xOffset, textsY, text);
            setTooltips(recipeVoltageText, texts);

            addChild(recipeVoltageText);
        }

        if (EUt.isInput()) {
            var voltageY = widgetHeight - 10;
            if (recipe.recipeType.isOffsetVoltageText()) {
                voltageY = widgetHeight - recipe.recipeType.getVoltageTextOffset();
            }
            var button = new Button();
            button.setText(tierText, false);
            button.textStyle(style -> style.textColor(-1).textShadow(false).adaptiveWidth(true));
            button.buttonStyle(style -> style.baseTexture(IGuiTexture.EMPTY).hoverTexture(IGuiTexture.EMPTY)
                    .pressedTexture(IGuiTexture.EMPTY));
            var voltageX = getVoltageXOffset(tier, widgetWidth) - xOffset;
            var textWidth = Minecraft.getInstance().font.width(tierText);
            voltageTextY = voltageY;
            var finalY = voltageY;
            button.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(voltageX).top(finalY)
                    .width(textWidth + 4).height(10).paddingAll(0));
            button.addEventListener(UIEvents.MOUSE_DOWN, event -> setRecipeOC(event.button, event.isShiftDown()));
            button.style(style -> style.tooltips(LangHandler.getMultiLang("gtceu.oc.tooltip", GTValues.VNF[minTier])
                    .toArray(Component[]::new)));
            addChild(this.voltageTextWidget = button);
        }
    }

    private List<Component> getOverclockDurationTexts(int ocs, int perfectOCs) {
        List<Component> multiplierTexts = getDurationMultiplierTexts();

        if (ocs == 0 && multiplierTexts.isEmpty()) return List.of();

        List<Component> texts = new ArrayList<>();

        texts.add(Component.translatable("gtceu.recipe.oc.duration.base",
                FormattingUtil.formatDurationShort(recipe.duration, Long.MAX_VALUE)));

        if (ocs > perfectOCs) {
            texts.add(Component.translatable("gtceu.recipe.oc.duration.normal", ocs - perfectOCs,
                    (int) OverclockingLogic.STD_DURATION_FACTOR_INV));
        }
        if (perfectOCs > 0) {
            texts.add(Component.translatable("gtceu.recipe.oc.duration.perfect",
                    Component.literal(Integer.toString(perfectOCs)).withStyle(ChatFormatting.GREEN),
                    (int) OverclockingLogic.PERFECT_DURATION_FACTOR_INV));
        }

        texts.addAll(multiplierTexts);

        return texts;
    }

    private List<Component> getOverclockUsageTexts(long baseEUt, OverclockingLogic.OCResult result) {
        List<Component> texts = new ArrayList<>();
        List<Component> multiplierTexts = getEUtMultiplierTexts();

        if (result.ocLevel() == 0 && multiplierTexts.isEmpty()) return texts;

        texts.add(Component.translatable("gtceu.recipe.oc.usage.base", FormattingUtil.formatNumbers(baseEUt)));

        if (result.ocLevel() > 0) {
            texts.add(Component.translatable("gtceu.recipe.oc.usage.overclocks", result.ocLevel(),
                    (int) OverclockingLogic.STD_VOLTAGE_FACTOR));
        }

        texts.addAll(multiplierTexts);

        return texts;
    }

    protected OverclockingLogic createOCLogic(boolean perfect) {
        return perfect ? OverclockingLogic.PERFECT_OVERCLOCK : OverclockingLogic.NON_PERFECT_OVERCLOCK;
    }

    protected int getBaseDuration() {
        return recipe.duration;
    }

    protected double getDurationMultiplier() {
        return 1;
    }

    protected List<Component> getDurationMultiplierTexts() {
        return List.of();
    }

    protected double getEUtMultiplier() {
        return 1;
    }

    protected List<Component> getEUtMultiplierTexts() {
        return List.of();
    }

    protected int getPerfectOCs(OverclockingLogic.OCResult result) {
        return perfectOC ? result.ocLevel() : 0;
    }

    protected void onRecipeOverclockWidgetUpdated() {}

    private void addButtons() {
        if (FMLLoader.isProduction()) return;
        // add a recipe id getter, btw all the things can only click within the WidgetGroup while using EMI
        int x = widgetWidth - xOffset - 18;
        int y = widgetHeight - 30;
        var button = new Button();
        button.noText();
        button.buttonStyle(style -> {
            var texture = IGuiTexture.group(GuiTextures.BUTTON, new TextTexture("ID"));
            style.baseTexture(texture).hoverTexture(GuiTextures.highlighted(texture))
                    .pressedTexture(GuiTextures.highlighted(texture));
        });
        button.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(x).top(y).width(15).height(15));
        button.setOnClick(event -> Minecraft.getInstance().keyboardHandler
                .setClipboard(event.isShiftDown() ? getSizeInfo() : recipe.id.toString()));
        button.style(style -> style.tooltips("click to copy: " + recipe.id,
                "shift click to copy: " + getSizeInfo()));
        addChild(button);
    }

    private String getSizeInfo() {
        return recipe.recipeType.registryName + " width: " + widgetWidth + " (template " +
                recipe.recipeType.getRecipeUI().getOriginalWidth() + ", min " +
                recipe.recipeType.getRecipeUI().getMinWidth() + "), height: " + widgetHeight;
    }

    public static int getVoltageXOffset(int tier, int width) {
        int x = width - switch (tier) {
            case ULV, LuV, ZPM, UHV, UEV, UXV -> 20;
            case OpV, MAX -> 22;
            case UIV -> 18;
            case IV -> 12;
            default -> 14;
        };
        if (!GTCEu.Mods.isEMILoaded()) {
            x -= 3;
        }
        return x;
    }

    protected void updateOC(boolean perfect) {
        perfectOC = perfect && recipe.recipeType != GTRecipeTypes.FUSION_RECIPES;

        ocLogic = createOCLogic(perfect);

        if (recipe.recipeType == GTRecipeTypes.FUSION_RECIPES) {
            ocLogic = FusionReactorMachine.FUSION_OC;
        }

        setRecipeOverclockWidget(ocLogic);
        setRecipeWidget();
    }

    public void setRecipeOC(int button, boolean isShiftClick) {
        if (GTUtil.isAltDown()) {
            isShiftClick = true;
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            setTier(tier + 1);
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            setTier(tier - 1);
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
            setTierToMin();
        }

        updateOC(isShiftClick);
    }

    private void setRecipeOverclockWidget(OverclockingLogic logic) {
        EnergyStack inputEUt = recipe.getInputEUt();
        String tierText = GTValues.VNF[tier];
        int duration = recipe.duration;
        List<Component> ocDurationTexts = List.of();
        List<Component> ocUsageTexts = List.of();

        int baseDuration = getBaseDuration();
        double durationMultiplier = getDurationMultiplier();
        double eutMultiplier = getEUtMultiplier();

        if ((tier > minTier || baseDuration != recipe.duration || durationMultiplier != 1 || eutMultiplier != 1) &&
                !inputEUt.isEmpty()) {
            int ocs = Math.max(0, tier - minTier - (minTier == ULV ? 1 : 0));
            var params = new OverclockingLogic.OCParams(inputEUt.voltage(), baseDuration, ocs, ocs, 1);
            var result = logic.runOverclockingLogic(params, V[tier]);

            if (recipe.recipeType != GTRecipeTypes.FUSION_RECIPES) {
                ocDurationTexts = getOverclockDurationTexts(result.ocLevel(), getPerfectOCs(result));
                ocUsageTexts = getOverclockUsageTexts(inputEUt.getTotalEU(), result);
            }

            duration = Math.max(1, (int) (baseDuration * result.durationMultiplier()));
            duration = Math.max(1, (int) (duration * durationMultiplier));
            inputEUt = inputEUt.multiplyVoltage(result.eutMultiplier() * eutMultiplier);

            if (tier > minTier) tierText = tierText.formatted(ChatFormatting.ITALIC);
        }

        voltageTextWidget.setText(tierText, false);
        var voltageX = getVoltageXOffset(tier, widgetWidth) - xOffset;
        var textWidth = Minecraft.getInstance().font.width(tierText);
        voltageTextWidget.layout(layout -> layout.left(voltageX).width(textWidth + 4));

        onRecipeOverclockWidgetUpdated();

        var minVoltageTier = GTUtil.getTierByVoltage(inputEUt.voltage());
        long euTotal = inputEUt.getTotalEU();
        float minAmperage = (float) euTotal / GTValues.V[minVoltageTier];

        if (recipeDurationText != null) {
            var durationComponent = Component.translatable(
                    LayeredRecipeHelper.hasLayeredSteps(recipe) ? "gtceu.recipe.total_duration" :
                            "gtceu.recipe.duration",
                    FormattingUtil.formatDurationShort(duration, Long.MAX_VALUE));
            List<Component> durationTexts = new ArrayList<>();

            if (!ConfigHolder.INSTANCE.client.compactFormatting) {
                durationTexts.addAll(FormattingUtil.formatDurationLongParts(duration));
            }

            durationTexts.addAll(ocDurationTexts);

            if (durationTexts.isEmpty()) {
                recipeDurationText.setText(durationComponent);
            } else {
                recipeDurationText.setText(durationComponent.withStyle(ChatFormatting.UNDERLINE));
                recipeDurationText.getTextStyle().textColor(-1).textShadow(true);
            }

            setTooltips(recipeDurationText, durationTexts);
        }

        if (recipeTotalEUText != null) {
            long euTotalDuration = euTotal * duration;

            if (recipe.data.getBoolean("duration_is_total_cwu") &&
                    recipe.tickInputs.containsKey(CWURecipeCapability.CAP)) {
                int minimumCWUt = Math.max(recipe.tickInputs.get(CWURecipeCapability.CAP).stream()
                        .map(Content::getContent).mapToInt(CWURecipeCapability.CAP::of).sum(), 1);

                recipeTotalEUText.setText(
                        Component.translatable("gtceu.recipe.max_eu",
                                FormattingUtil.formatNumberReadable(euTotalDuration / minimumCWUt))
                                .withStyle(ChatFormatting.UNDERLINE));
                setTooltips(recipeTotalEUText, List.of(Component.translatable("gtceu.recipe.eu.pure",
                        FormattingUtil.formatNumbers(euTotalDuration / minimumCWUt))));
            } else {
                recipeTotalEUText.setText(
                        Component.translatable("gtceu.recipe.total",
                                FormattingUtil.formatNumberReadable(euTotalDuration))
                                .withStyle(ChatFormatting.UNDERLINE));
                setTooltips(recipeTotalEUText, List.of(Component.translatable("gtceu.recipe.eu.pure",
                        FormattingUtil.formatNumbers(euTotalDuration))));
            }
        }

        if (recipeVoltageText != null) {
            List<Component> texts = new ArrayList<>();

            if (euTotal > 1000) texts.add(Component.translatable("gtceu.recipe.eu.total",
                    FormattingUtil.formatNumbers(euTotal)));

            texts.add(Component.translatable("gtceu.recipe.eu.amp_notation",
                    FormattingUtil.formatNumber2Places(minAmperage), GTValues.VNF[minVoltageTier]));
            texts.addAll(ocUsageTexts);
            recipeVoltageText.setText(
                    Component.translatable("gtceu.recipe.eu", FormattingUtil.formatNumberReadable(euTotal))
                            .withStyle(ChatFormatting.UNDERLINE));
            setTooltips(recipeVoltageText, texts);
        }
    }

    public static void setConsumedChance(Content content, ChanceLogic logic, List<Component> tooltips, int recipeTier,
                                         int chanceTier, ChanceBoostFunction function) {
        setConsumedChance(true, content, logic, tooltips, recipeTier, chanceTier, function);
    }

    public static void setConsumedChance(boolean isInput, Content content, ChanceLogic logic, List<Component> tooltips,
                                         int recipeTier,
                                         int chanceTier, ChanceBoostFunction function) {
        if (content.chance < ChanceLogic.getMaxChancedValue()) {
            int boostedChance = function.getBoostedChance(content, recipeTier, chanceTier);
            if (boostedChance == 0) {
                tooltips.add(Component
                        .translatable(isInput ? "gtceu.gui.content.chance_nc" : "gtceu.gui.content.chance_np"));
            } else {
                float baseChanceFloat = 100f * content.chance / content.maxChance;
                if (content.tierChanceBoost != 0) {
                    float boostedChanceFloat = 100f * boostedChance / content.maxChance;

                    if (logic != ChanceLogic.NONE && logic != ChanceLogic.OR) {
                        tooltips.add(Component.translatable("gtceu.gui.content.chance_base_logic",
                                FormattingUtil.formatNumber2Places(baseChanceFloat), logic.getTranslation())
                                .withStyle(ChatFormatting.YELLOW));
                    } else {
                        tooltips.add(
                                FormattingUtil.formatPercentage2Places("gtceu.gui.content.chance_base",
                                        baseChanceFloat));
                    }

                    String key = "gtceu.gui.content.chance_tier_boost_" +
                            ((content.tierChanceBoost > 0) ? "plus" : "minus");
                    tooltips.add(FormattingUtil.formatPercentage2Places(key,
                            Math.abs(100f * content.tierChanceBoost / content.maxChance)));

                    if (logic != ChanceLogic.NONE && logic != ChanceLogic.OR) {
                        tooltips.add(Component.translatable("gtceu.gui.content.chance_boosted_logic",
                                FormattingUtil.formatNumber2Places(boostedChanceFloat), logic.getTranslation())
                                .withStyle(ChatFormatting.YELLOW));
                    } else {
                        tooltips.add(
                                FormattingUtil.formatPercentage2Places("gtceu.gui.content.chance_boosted",
                                        boostedChanceFloat));
                    }
                } else {
                    if (logic != ChanceLogic.NONE && logic != ChanceLogic.OR) {
                        tooltips.add(Component.translatable("gtceu.gui.content.chance_no_boost_logic",
                                FormattingUtil.formatNumber2Places(baseChanceFloat), logic.getTranslation())
                                .withStyle(ChatFormatting.YELLOW));
                    } else {
                        tooltips.add(
                                FormattingUtil.formatPercentage2Places("gtceu.gui.content.chance_no_boost",
                                        baseChanceFloat));
                    }
                }
            }
        }
    }

    private void setTier(int tier) {
        this.tier = Mth.clamp(tier, minTier, GTValues.MAX);
    }

    private void setTierToMin() {
        setTier(minTier);
    }

    public void collectStorage(Table<IO, RecipeCapability<?>, Object> extraTable,
                               Table<IO, RecipeCapability<?>, List<Content>> extraContents, GTRecipe recipe) {
        for (var entry : recipe.inputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            List<Content> contents = entry.getValue();

            extraContents.put(IO.IN, cap, contents);
        }
        for (var entry : recipe.tickInputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            List<Content> contents = entry.getValue();

            if (extraContents.get(IO.IN, cap) == null) {
                extraContents.put(IO.IN, cap, contents);
            } else {
                ArrayList<Content> fullContents = new ArrayList<>(extraContents.get(IO.IN, cap));
                fullContents.addAll(contents);
                extraContents.put(IO.IN, cap, fullContents);
            }
        }
        if (extraContents.containsRow(IO.IN)) {
            Map<RecipeCapability<?>, List<Object>> inputCapabilities = new Object2ObjectLinkedOpenHashMap<>();
            for (var entry : extraContents.row(IO.IN).entrySet()) {
                RecipeCapability<?> cap = entry.getKey();
                inputCapabilities.put(cap, cap.createXEIContainerContents(entry.getValue(), recipe, IO.IN));
            }

            for (var entry : inputCapabilities.entrySet()) {
                while (entry.getValue().size() < recipe.recipeType.getMaxInputs(entry.getKey()))
                    entry.getValue().add(null);
                var container = entry.getKey().createXEIContainer(entry.getValue());
                if (container != null) {
                    extraTable.put(IO.IN, entry.getKey(), container);
                }
            }
        }

        for (var entry : recipe.outputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            List<Content> contents = entry.getValue();
            if (cap == ItemRecipeCapability.CAP) {
                contents = LootTableOutputs.collapseForDisplay(recipe, contents);
            }

            extraContents.put(IO.OUT, cap, contents);
        }
        for (var entry : recipe.tickOutputs.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            List<Content> contents = entry.getValue();

            if (extraContents.get(IO.OUT, cap) == null) {
                extraContents.put(IO.OUT, cap, contents);
            } else {
                ArrayList<Content> fullContents = new ArrayList<>(extraContents.get(IO.OUT, cap));
                fullContents.addAll(contents);
                extraContents.put(IO.OUT, cap, fullContents);
            }
        }
        if (extraContents.containsRow(IO.OUT)) {
            Map<RecipeCapability<?>, List<Object>> outputCapabilities = new Object2ObjectLinkedOpenHashMap<>();
            for (var entry : extraContents.row(IO.OUT).entrySet()) {
                RecipeCapability<?> cap = entry.getKey();
                outputCapabilities.put(cap, cap.createXEIContainerContents(entry.getValue(), recipe, IO.OUT));
            }
            for (var entry : outputCapabilities.entrySet()) {
                while (entry.getValue().size() < recipe.recipeType.getMaxOutputs(entry.getKey()))
                    entry.getValue().add(null);
                var container = entry.getKey().createXEIContainer(entry.getValue());
                if (container != null) {
                    extraTable.put(IO.OUT, entry.getKey(), container);
                }
            }
        }
    }

    public void addSlots(Table<IO, RecipeCapability<?>, List<Content>> contentTable, UIElement group,
                         GTRecipe recipe) {
        for (var capabilityEntry : contentTable.rowMap().entrySet()) {
            IO io = capabilityEntry.getKey();
            for (var contentsEntry : capabilityEntry.getValue().entrySet()) {
                RecipeCapability<?> cap = contentsEntry.getKey();
                int rawNonTickCount = (io == IO.IN ? recipe.getInputContents(cap) : recipe.getOutputContents(cap))
                        .size();
                int nonTickCount = io == IO.OUT && cap == ItemRecipeCapability.CAP ?
                        LootTableOutputs.displaySize(recipe, rawNonTickCount) : rawNonTickCount;
                List<Content> contents = contentsEntry.getValue();
                // bind fluid out overlay
                var widgetClass = cap.getWidgetClass();
                if (widgetClass != null) {
                    WidgetUtils.widgetByIdForEach(group, "^%s_[0-9]+$".formatted(cap.slotName(io)), widgetClass,
                            widget -> {
                                var index = WidgetUtils.widgetIdIndex(widget);
                                if (index >= 0 && index < contents.size()) {
                                    var content = contents.get(index);
                                    boolean hideOC = recipe.getType() == GTRecipeTypes.MACERATOR_RECIPES &&
                                            tier < GTValues.HV && io == IO.OUT && content.chance < content.maxChance;
                                    int boostedChance = hideOC ? 0 : recipe.getType().getChanceFunction()
                                            .getBoostedChance(content, minTier, tier);

                                    cap.applyWidgetInfo(widget, index, true, io, null, recipe.getType(), recipe,
                                            content,
                                            null, minTier, tier);
                                    var overlay = content.createOverlay(index >= nonTickCount,
                                            recipe.getTickPeriod(), minTier, tier,
                                            !hideOC, hideOC ? ChanceBoostFunction.fixed(boostedChance) :
                                                    recipe.getType().getChanceFunction());
                                    widget.style(style -> style.overlay(overlay));
                                }
                            });
                }
            }
        }
    }
}
