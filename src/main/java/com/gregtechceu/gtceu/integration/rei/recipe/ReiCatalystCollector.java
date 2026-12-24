package com.gregtechceu.gtceu.integration.rei.recipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.integration.xei.XeiIngredientCollector;

import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.FluidStack;

import dev.architectury.hooks.fluid.forge.FluidStackHooksForge;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

class ReiCatalystCollector implements XeiIngredientCollector {

    private final List<EntryIngredient> catalysts = new ArrayList<>();

    static List<EntryIngredient> collect(GTRecipe recipe) {
        var collector = new ReiCatalystCollector();
        XeiIngredientCollector.collect(collector, recipe);
        return List.copyOf(collector.catalysts);
    }

    @Override
    public void item(IngredientIO io, Ingredient ingredient) {
        if (io != IngredientIO.CATALYST) return;
        itemStacks(io, Arrays.asList(SizedIngredient.getInner(ingredient).getItems()));
    }

    @Override
    public void fluid(IngredientIO io, FluidIngredient ingredient) {
        if (io != IngredientIO.CATALYST) return;
        var stacks = ingredient instanceof IntProviderFluidIngredient ranged ? ranged.getInner().getStacks() :
                ingredient.getStacks();
        fluidStacks(io, Arrays.asList(stacks));
    }

    @Override
    public void itemStacks(IngredientIO io, Collection<ItemStack> stacks) {
        if (io != IngredientIO.CATALYST) return;
        add(EntryIngredients.ofItemStacks(stacks.stream().filter(stack -> !stack.isEmpty()).toList()));
    }

    @Override
    public void fluidStacks(IngredientIO io, Collection<FluidStack> stacks) {
        if (io != IngredientIO.CATALYST) return;
        add(EntryIngredient.of(stacks.stream()
                .filter(stack -> !stack.isEmpty())
                .map(stack -> EntryStacks.of(FluidStackHooksForge.fromForge(stack)))
                .toList()));
    }

    private void add(EntryIngredient ingredient) {
        if (!ingredient.isEmpty()) catalysts.add(ingredient);
    }
}
