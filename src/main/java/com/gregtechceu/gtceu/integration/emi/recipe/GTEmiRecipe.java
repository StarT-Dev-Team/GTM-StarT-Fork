package com.gregtechceu.gtceu.integration.emi.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.LayeredRecipeHelper;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class GTEmiRecipe extends GTModularUIEmiRecipe {

    final EmiRecipeCategory category;
    final GTRecipe recipe;

    public GTEmiRecipe(GTRecipe recipe, EmiRecipeCategory category) {
        this.category = category;
        this.recipe = recipe;
    }

    @Override
    protected ModularUI createModularUI() {
        return GTRecipeWidget.createModularUI(recipe);
    }

    @Override
    protected EmiRecipeIngredients collectIngredients() {
        var builder = EmiRecipeIngredients.builder();

        var steps = LayeredRecipeHelper.getLayeredSteps(recipe);
        if (steps == null || steps.isEmpty()) steps = List.of(recipe);
        for (GTRecipe step : steps) {
            collectContents(builder, step, step.inputs, IO.IN);
            collectContents(builder, step, step.tickInputs, IO.IN);
        }

        GTRecipe lastStep = steps.get(steps.size() - 1);
        collectContents(builder, lastStep, lastStep.outputs, IO.OUT);
        collectContents(builder, lastStep, lastStep.tickOutputs, IO.OUT);

        for (RecipeCondition<?> condition : recipe.conditions) {
            condition.collectXeiIngredients(builder, recipe);
        }

        var typeIngredients = recipe.recipeType.getXeiIngredients();
        if (typeIngredients != null) typeIngredients.accept(recipe, builder);

        return builder.build();
    }

    private static void collectContents(EmiRecipeIngredients.Builder builder, GTRecipe recipe,
                                        Map<RecipeCapability<?>, List<Content>> contents, IO io) {
        contents.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(RecipeCapability.COMPARATOR))
                .forEach(entry -> entry.getKey().collectXeiIngredients(builder, recipe, entry.getValue(), io));
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return recipe.getId();
    }

    @Override
    public int getDisplayWidth() {
        return recipe.recipeType.getRecipeUI().getJEISize().width;
    }

    @Override
    public int getDisplayHeight() {
        return recipe.recipeType.getRecipeUI().getJEISize().height;
    }
}
