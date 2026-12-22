package com.gregtechceu.gtceu.integration.xei;

import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;

import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.FluidStack;

import java.util.Collection;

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
}
