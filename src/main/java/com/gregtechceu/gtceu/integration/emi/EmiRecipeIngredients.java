package com.gregtechceu.gtceu.integration.emi;

import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderFluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.integration.xei.entry.fluid.FluidEntryList;
import com.gregtechceu.gtceu.integration.xei.entry.item.ItemEntryList;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fluids.FluidStack;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record EmiRecipeIngredients(List<EmiIngredient> inputs, List<EmiIngredient> catalysts, List<EmiStack> outputs) {

    public static Builder builder() {
        return new Builder();
    }

    public static EmiIngredient of(Ingredient ingredient) {
        int amount = getAmount(ingredient);
        List<EmiStack> stacks = new ArrayList<>();
        for (ItemStack stack : SizedIngredient.getInner(ingredient).getItems()) {
            if (!stack.isEmpty()) stacks.add(EmiStack.of(stack, 1));
        }

        return EmiIngredient.of(stacks, amount);
    }

    public static EmiIngredient of(FluidIngredient ingredient) {
        boolean ranged = ingredient instanceof IntProviderFluidIngredient;
        List<EmiStack> stacks = new ArrayList<>();
        for (FluidStack stack : getFluidStacks(ingredient)) {
            stacks.add(EmiStack.of(stack.getRawFluid(), stack.getTag(), 1));
        }

        return EmiIngredient.of(stacks, ranged ? 1 : ingredient.getAmount());
    }

    private static int getAmount(Ingredient ingredient) {
        return ingredient instanceof SizedIngredient sized && !(sized.getInner() instanceof IntProviderIngredient) ?
                sized.getAmount() : 1;
    }

    private static FluidStack[] getFluidStacks(FluidIngredient ingredient) {
        return ingredient instanceof IntProviderFluidIngredient ranged ? ranged.getInner().getStacks() :
                ingredient.getStacks();
    }

    public static class Builder {

        private final List<EmiIngredient> inputs = new ArrayList<>();
        private final List<EmiIngredient> catalysts = new ArrayList<>();
        private final List<EmiStack> outputs = new ArrayList<>();

        public Builder input(EmiIngredient ingredient) {
            if (!ingredient.isEmpty()) inputs.add(ingredient);

            return this;
        }

        public Builder catalyst(EmiIngredient ingredient) {
            if (!ingredient.isEmpty()) catalysts.add(ingredient);

            return this;
        }

        public Builder output(EmiStack stack) {
            if (!stack.isEmpty()) outputs.add(stack);

            return this;
        }

        public Builder output(Ingredient ingredient) {
            ItemStack[] stacks = SizedIngredient.getInner(ingredient).getItems();

            if (stacks.length > 0) output(EmiStack.of(stacks[0], getAmount(ingredient)));

            return this;
        }

        public Builder output(FluidIngredient ingredient) {
            FluidStack[] stacks = getFluidStacks(ingredient);

            if (stacks.length > 0) {
                int amount = (ingredient instanceof IntProviderFluidIngredient) ? 1 : ingredient.getAmount();
                output(EmiStack.of(stacks[0].getRawFluid(), stacks[0].getTag(), amount));
            }

            return this;
        }

        public Builder catalysts(Collection<ItemStack> stacks) {
            for (ItemStack stack : stacks) catalyst(EmiStack.of(stack));

            return this;
        }

        public Builder outputs(Collection<ItemStack> stacks) {
            for (ItemStack stack : stacks) output(EmiStack.of(stack));

            return this;
        }

        public Builder itemInputs(Collection<@Nullable ItemEntryList> entries) {
            for (ItemEntryList entry : entries) {
                if (entry == null) continue;

                input(EmiIngredient.of(entry.getStacks().stream()
                        .filter(stack -> !stack.isEmpty())
                        .map(EmiStack::of)
                        .toList()));
            }

            return this;
        }

        public Builder fluidInputs(Collection<FluidEntryList> entries) {
            for (FluidEntryList entry : entries) {
                input(EmiIngredient.of(entry.getStacks().stream()
                        .filter(stack -> !stack.isEmpty())
                        .map(stack -> EmiStack.of(stack.getFluid(), stack.getTag(), stack.getAmount()))
                        .toList()));
            }

            return this;
        }

        public EmiRecipeIngredients build() {
            return new EmiRecipeIngredients(List.copyOf(inputs), List.copyOf(catalysts), List.copyOf(outputs));
        }
    }
}
