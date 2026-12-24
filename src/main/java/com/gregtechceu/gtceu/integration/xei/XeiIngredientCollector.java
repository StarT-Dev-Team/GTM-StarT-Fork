package com.gregtechceu.gtceu.integration.xei;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.LayeredRecipeHelper;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;

import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface XeiIngredientCollector {

    void item(IngredientIO io, Ingredient ingredient);

    void fluid(IngredientIO io, FluidIngredient ingredient);

    /**
     * Add a single ingredient that accepts any of the stacks. Only the first one is used for outputs.
     */
    void itemStacks(IngredientIO io, Collection<ItemStack> stacks);

    /**
     * Add a single ingredient that accepts any of the stacks. Only the first one is used for outputs.
     */
    void fluidStacks(IngredientIO io, Collection<FluidStack> stacks);

    /**
     * Add every ingredient of the recipe, including those from its conditions and recipe type.
     */
    static void collect(XeiIngredientCollector collector, GTRecipe recipe) {
        var steps = LayeredRecipeHelper.getLayeredSteps(recipe);
        if (steps == null || steps.isEmpty()) steps = List.of(recipe);
        for (GTRecipe step : steps) {
            collectContents(collector, step, step.inputs, IO.IN);
            collectContents(collector, step, step.tickInputs, IO.IN);
        }

        GTRecipe lastStep = steps.get(steps.size() - 1);
        collectContents(collector, lastStep, lastStep.outputs, IO.OUT);
        collectContents(collector, lastStep, lastStep.tickOutputs, IO.OUT);

        for (RecipeCondition<?> condition : recipe.conditions) {
            condition.collectXeiIngredients(collector, recipe);
        }

        var typeIngredients = recipe.recipeType.getXeiIngredients();
        if (typeIngredients != null) typeIngredients.accept(recipe, collector);
    }

    private static void collectContents(XeiIngredientCollector collector, GTRecipe recipe,
                                        Map<RecipeCapability<?>, List<Content>> contents, IO io) {
        contents.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(RecipeCapability.COMPARATOR))
                .forEach(entry -> entry.getKey().collectXeiIngredients(collector, recipe, entry.getValue(), io));
    }
}
