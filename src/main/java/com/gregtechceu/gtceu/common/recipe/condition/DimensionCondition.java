package com.gregtechceu.gtceu.common.recipe.condition;

import com.gregtechceu.gtceu.api.data.DimensionMarker;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTRecipeConditions;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.xei.XeiIngredientCollector;
import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;

import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.integration.xei.IngredientIO;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.vfyjxf.taffy.style.TaffyPosition;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@NoArgsConstructor
public class DimensionCondition extends RecipeCondition<DimensionCondition> {

    // spotless:off
    public static final Codec<DimensionCondition> CODEC = RecordCodecBuilder.create(instance -> RecipeCondition.isReverse(instance).and(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(DimensionCondition::getDimension)
    ).apply(instance, DimensionCondition::new));
    // spotless:on

    @Getter
    private ResourceKey<Level> dimension;

    public DimensionCondition(ResourceKey<Level> dimension) {
        this.dimension = dimension;
    }

    public DimensionCondition(boolean isReverse, ResourceKey<Level> dimension) {
        super(isReverse);
        this.dimension = dimension;
    }

    @Override
    public RecipeConditionType<DimensionCondition> getType() {
        return GTRecipeConditions.DIMENSION;
    }

    @Override
    public boolean isOr() {
        return true;
    }

    @Override
    public Component getTooltips() {
        return Component.translatable("recipe.condition.dimension.tooltip", dimension);
    }

    @Override
    public boolean isXeiVisible() {
        return false;
    }

    public DimensionMarker getDimensionMarker() {
        return GTRegistries.DIMENSION_MARKERS.getOrDefault(this.dimension.location(),
                new DimensionMarker(DimensionMarker.MAX_TIER, () -> Blocks.BARRIER, this.dimension.toString()));
    }

    @Override
    public UIElement createCustomXeiWidget(@NotNull GTRecipeWidget widget, @NotNull GTRecipe recipe) {
        var xOffset = recipe.recipeType.getRecipeUI().getJEISize().width - widget.getXOffset() - 44;
        var yOffset = recipe.recipeType.getRecipeUI().getJEISize().height - 32;

        DimensionMarker dimMarker = getDimensionMarker();
        ItemStack icon = dimMarker.getIcon();
        var dimSlot = new ItemSlot().setItem(icon).xeiRecipeIngredient(IngredientIO.INPUT);
        dimSlot.layout(l -> l.positionType(TaffyPosition.ABSOLUTE).left(xOffset).top(yOffset));
        dimSlot.style(s -> s.backgroundTexture(IGuiTexture.EMPTY));
        if (ConfigHolder.INSTANCE.compat.showDimensionTier) {
            dimSlot.slotStyle(s -> s.slotOverlay(
                    new TextTexture("T" + (dimMarker.tier >= DimensionMarker.MAX_TIER ? "?" : dimMarker.tier))
                            .scale(0.75f).transform(-3.0f, 5.0f)));
        }
        return dimSlot;
    }

    @Override
    public void collectXeiIngredients(@NotNull XeiIngredientCollector collector, @NotNull GTRecipe recipe) {
        collector.itemStacks(IngredientIO.INPUT, List.of(getDimensionMarker().getIcon()));
    }

    @Override
    public boolean testCondition(@NotNull GTRecipe recipe, @NotNull RecipeLogic recipeLogic) {
        Level level = recipeLogic.machine.self().getLevel();
        return level != null && dimension.location().equals(level.dimension().location());
    }

    @Override
    public DimensionCondition createTemplate() {
        return new DimensionCondition();
    }
}
