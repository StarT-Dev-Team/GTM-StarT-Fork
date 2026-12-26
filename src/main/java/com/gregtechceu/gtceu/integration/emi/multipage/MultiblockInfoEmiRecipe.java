package com.gregtechceu.gtceu.integration.emi.multipage;

import com.gregtechceu.gtceu.api.gui.widget.PatternPreviewWidget;
import com.gregtechceu.gtceu.api.gui.widget.preview.MBPattern;
import com.gregtechceu.gtceu.api.gui.widget.preview.PartInfo;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;

import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.integration.xei.XEITooltipContext;
import com.lowdragmc.lowdraglib2.integration.xei.emi.EMIRecipeSlotWidget;
import com.lowdragmc.lowdraglib2.integration.xei.emi.LDLibEMIPlugin;
import com.lowdragmc.lowdraglib2.integration.xei.emi.ModularUIEMIWidget;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.vfyjxf.taffy.style.TaffyPosition;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MultiblockInfoEmiRecipe extends GTModularUIEmiRecipe {

    private final MultiblockMachineDefinition definition;
    @Nullable
    private PatternPreviewWidget activeWidget;

    public MultiblockInfoEmiRecipe(MultiblockMachineDefinition definition) {
        this.definition = definition;
    }

    @Override
    protected ModularUI createModularUI() {
        activeWidget = PatternPreviewWidget.getPatternWidget(definition);

        var controllerSlot = new ItemSlot();
        controllerSlot.setItem(definition.asStack(), false);
        controllerSlot.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE)
                .left(PatternPreviewWidget.WIDGET_WIDTH - 22).top(10));
        controllerSlot.style(style -> style.backgroundTexture(IGuiTexture.EMPTY));
        activeWidget.addChild(controllerSlot);

        return GTXEIUI.of(activeWidget);
    }

    @Override
    public int getDisplayWidth() {
        return PatternPreviewWidget.WIDGET_WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return PatternPreviewWidget.WIDGET_HEIGHT;
    }

    @Override
    protected void addSlotWidgets(WidgetHolder widgets, ModularUIEMIWidget uiWidget) {
        var modularUI = uiWidget.modularUI;

        widgets.add(new EMIRecipeSlotWidget(
                () -> getHoveredStack(modularUI),
                uiWidget::getLocalToWorld,
                (mouseX, mouseY) -> modularUI.getLastHoveredElement() instanceof ItemSlot slot &&
                        slot.isMouseOverElement(mouseX, mouseY),
                () -> getHoveredBounds(modularUI),
                () -> modularUI.getLastHoveredElement() instanceof ItemSlot slot ?
                        XEITooltipContext.RECIPE_SLOT.collectTooltips(slot) : null))
                .recipeContext(this);
    }

    private static EmiStack getHoveredStack(ModularUI modularUI) {
        return EmiStack.of(modularUI.getLastHoveredElement() instanceof ItemSlot slot ? slot.getValue() :
                modularUI.getTooltipStack());
    }

    private static Bounds getHoveredBounds(ModularUI modularUI) {
        var hovered = modularUI.getLastHoveredElement();

        if (hovered == null || getHoveredStack(modularUI).isEmpty()) return Bounds.EMPTY;

        return LDLibEMIPlugin.getBounds(hovered);
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        var builder = EmiRecipeIngredients.builder().output(EmiStack.of(definition.getItem()));
        var shapes = this.definition.getMatchingShapes();

        if (!shapes.isEmpty()) {
            var parts = PartInfo.gather(shapes.get(0)).values();
            toIngredients(PartInfo.toSortedStacks(parts)).forEach(builder::input);
        }

        return builder.build();
    }

    @Override
    public List<EmiIngredient> getInputs() {
        if (activeWidget != null) {
            MBPattern pattern = PatternPreviewWidget.getPattern(definition, activeWidget.getIndex());
            if (pattern != null) return toIngredients(pattern.parts);
        }
        return super.getInputs();
    }

    private static List<EmiIngredient> toIngredients(List<List<ItemStack>> parts) {
        return parts.stream()
                .filter(stacks -> !stacks.isEmpty())
                .map(stacks -> EmiIngredient.of(stacks.stream().map(EmiStack::of).toList(), stacks.get(0).getCount()))
                .toList();
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return MultiblockInfoEmiCategory.CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return definition.getId().withPrefix("/");
    }
}
