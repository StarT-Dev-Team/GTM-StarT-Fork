package com.gregtechceu.gtceu.integration.rei.recipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.integration.xei.rei.ModularUIDisplay;

import net.minecraft.resources.ResourceLocation;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GTRecipeDisplay implements ModularUIDisplay {

    private final GTRecipe recipe;
    private final CategoryIdentifier<?> category;
    @Nullable
    private List<EntryIngredient> catalysts;

    public GTRecipeDisplay(GTRecipe recipe, CategoryIdentifier<?> category) {
        this.recipe = recipe;
        this.category = category;
    }

    @Override
    public Optional<ResourceLocation> getDisplayLocation() {
        return Optional.of(recipe.id);
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return category;
    }

    @Override
    public List<EntryIngredient> getInputEntries() {
        if (catalysts == null) catalysts = ReiCatalystCollector.collect(recipe);
        var inputs = ModularUIDisplay.super.getInputEntries();
        if (catalysts.isEmpty()) return inputs;
        var allInputs = new ArrayList<>(inputs);
        allInputs.addAll(catalysts);
        return allInputs;
    }

    @Override
    public List<EntryIngredient> getRequiredEntries() {
        return ModularUIDisplay.super.getInputEntries();
    }

    public ModularUI createModularUI() {
        return GTRecipeWidget.createModularUI(recipe);
    }
}
