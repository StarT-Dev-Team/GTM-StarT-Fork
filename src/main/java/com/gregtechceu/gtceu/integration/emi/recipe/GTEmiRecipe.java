package com.gregtechceu.gtceu.integration.emi.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.LayeredRecipeHelper;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.ResearchData;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntCircuitIngredient;
import com.gregtechceu.gtceu.common.recipe.condition.DimensionCondition;
import com.gregtechceu.gtceu.common.recipe.condition.ResearchCondition;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.emi.EmiRecipeIngredients;
import com.gregtechceu.gtceu.integration.emi.GTModularUIEmiRecipe;
import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;
import com.gregtechceu.gtceu.utils.ResearchManager;

import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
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
            addInputs(builder, step.inputs);
            addInputs(builder, step.tickInputs);
        }

        GTRecipe lastStep = steps.get(steps.size() - 1);
        addOutputs(builder, lastStep.outputs);
        addOutputs(builder, lastStep.tickOutputs);

        for (RecipeCondition<?> condition : recipe.conditions) {
            if (condition instanceof DimensionCondition dimension) {
                builder.input(EmiStack.of(dimension.getDimensionMarker().getIcon()));
            } else if (condition instanceof ResearchCondition research) {
                addResearchItems(builder, research);
            }
        }

        return builder.build();
    }

    private static void addInputs(EmiRecipeIngredients.Builder builder,
                                  Map<RecipeCapability<?>, List<Content>> contents) {
        for (Content content : contents.getOrDefault(ItemRecipeCapability.CAP, List.of())) {
            var ingredient = ItemRecipeCapability.CAP.of(content.content);
            var emiIngredient = EmiRecipeIngredients.of(ingredient);
            if (content.chance == 0 || ingredient instanceof IntCircuitIngredient) builder.catalyst(emiIngredient);
            else builder.input(emiIngredient);
        }

        for (Content content : contents.getOrDefault(FluidRecipeCapability.CAP, List.of())) {
            var emiIngredient = EmiRecipeIngredients.of(FluidRecipeCapability.CAP.of(content.content));
            if (content.chance == 0) builder.catalyst(emiIngredient);
            else builder.input(emiIngredient);
        }
    }

    private static void addOutputs(EmiRecipeIngredients.Builder builder,
                                   Map<RecipeCapability<?>, List<Content>> contents) {
        for (Content content : contents.getOrDefault(ItemRecipeCapability.CAP, List.of())) {
            builder.output(ItemRecipeCapability.CAP.of(content.content));
        }

        for (Content content : contents.getOrDefault(FluidRecipeCapability.CAP, List.of())) {
            builder.output(FluidRecipeCapability.CAP.of(content.content));
        }
    }

    private void addResearchItems(EmiRecipeIngredients.Builder builder, ResearchCondition condition) {
        if (!recipe.recipeType.isHasResearchSlot() || !ConfigHolder.INSTANCE.machines.enableResearch) return;

        List<EmiStack> dataItems = new ArrayList<>();
        for (ResearchData.ResearchEntry entry : condition.data) {
            ItemStack dataItem = entry.getDataItem().copy();
            ResearchManager.writeResearchToNBT(dataItem.getOrCreateTag(), entry.getResearchId(), recipe.recipeType);
            dataItems.add(EmiStack.of(dataItem));
        }

        builder.catalyst(EmiIngredient.of(dataItems));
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
