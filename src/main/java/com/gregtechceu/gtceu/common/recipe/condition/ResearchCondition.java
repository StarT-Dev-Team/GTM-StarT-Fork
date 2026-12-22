package com.gregtechceu.gtceu.common.recipe.condition;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.ResearchData;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.common.data.GTRecipeConditions;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.xei.XeiIngredientCollector;
import com.gregtechceu.gtceu.utils.ResearchManager;

import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class ResearchCondition extends RecipeCondition<ResearchCondition> {

    // spotless:off
    public static final Codec<ResearchCondition> CODEC = RecordCodecBuilder.create(instance -> RecipeCondition.isReverse(instance).and(
            ResearchData.CODEC.fieldOf("research").forGetter(ResearchCondition::getData)
    ).apply(instance, ResearchCondition::new));
    // spotless:on

    @Getter
    public ResearchData data;

    public ResearchCondition() {
        this.data = new ResearchData();
    }

    public ResearchCondition(boolean isReverse, ResearchData data) {
        super(isReverse);
        this.data = data;
    }

    @Override
    public RecipeConditionType<ResearchCondition> getType() {
        return GTRecipeConditions.RESEARCH;
    }

    @Override
    public Component getTooltips() {
        return Component.translatable("gtceu.recipe.research");
    }

    @Override
    public boolean testCondition(@NotNull GTRecipe recipe, @NotNull RecipeLogic recipeLogic) {
        return true;
    }

    @Override
    public void collectXeiIngredients(@NotNull XeiIngredientCollector collector, @NotNull GTRecipe recipe) {
        if (!recipe.recipeType.isHasResearchSlot() || !ConfigHolder.INSTANCE.machines.enableResearch) return;

        List<ItemStack> dataItems = new ArrayList<>();
        for (ResearchData.ResearchEntry entry : data) {
            ItemStack dataItem = entry.getDataItem().copy();
            ResearchManager.writeResearchToNBT(dataItem.getOrCreateTag(), entry.getResearchId(), recipe.recipeType);
            dataItems.add(dataItem);
        }

        collector.itemStacks(IngredientIO.CATALYST, dataItems);
    }

    @Override
    public ResearchCondition createTemplate() {
        return new ResearchCondition();
    }

    @Override
    public boolean isXeiVisible() {
        return false;
    }
}
