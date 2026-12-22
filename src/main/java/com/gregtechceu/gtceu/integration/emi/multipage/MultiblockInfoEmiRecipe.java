package com.gregtechceu.gtceu.integration.emi.multipage;

import com.gregtechceu.gtceu.api.gui.widget.PatternPreviewWidget;
import com.gregtechceu.gtceu.api.gui.widget.preview.MBPattern;
import com.gregtechceu.gtceu.api.gui.widget.preview.PartInfo;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.GTXEIUI;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MultiblockInfoEmiRecipe extends GTModularUIEmiRecipe {

    private final MultiblockMachineDefinition definition;
    private SlotWidget slotWidget;
    @Nullable
    private PatternPreviewWidget activeWidget;

    public MultiblockInfoEmiRecipe(MultiblockMachineDefinition definition) {
        this.definition = definition;
    }

    @Override
    protected ModularUI createModularUI() {
        activeWidget = PatternPreviewWidget.getPatternWidget(definition);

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
    public void addWidgets(WidgetHolder widgets) {
        super.addWidgets(widgets);
        // numbers gotten from the size of the widget
        slotWidget = new SlotWidget(EmiStack.of(definition.getItem().asItem()),
                PatternPreviewWidget.WIDGET_WIDTH - 22, 10)
                .recipeContext(this)
                .drawBack(false);

        widgets.add(slotWidget);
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
