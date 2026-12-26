package com.gregtechceu.gtceu.api.capability.recipe;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.content.SerializerFloat;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTMath;

import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.utils.LocalizationUtils;

import dev.vfyjxf.taffy.style.TaffyPosition;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.Collection;
import java.util.List;

public class StressRecipeCapability extends RecipeCapability<Float> {

    public final static StressRecipeCapability CAP = new StressRecipeCapability();

    protected StressRecipeCapability() {
        super("su", 0xFF77A400, false, 4, SerializerFloat.INSTANCE);
    }

    @Override
    public Float copyInner(Float content) {
        return content;
    }

    @Override
    public Float copyWithModifier(Float content, ContentModifier modifier) {
        return modifier.apply(content);
    }

    @Override
    public List<Object> compressIngredients(Collection<Object> ingredients) {
        return List.of(ingredients.stream().map(Float.class::cast).reduce(0f, Float::sum));
    }

    @Override
    public int getMaxParallelByInput(IRecipeCapabilityHolder holder, GTRecipe recipe, int limit, boolean tick) {
        if (!holder.hasCapabilityProxies()) return 0;
        var inputs = (tick ? recipe.tickInputs : recipe.inputs).get(this);
        if (inputs == null || inputs.isEmpty()) return limit;

        float recipeStress = 0f;
        for (Content content : inputs) {
            recipeStress += of(content.content);
        }
        if (recipeStress <= 0f) return limit;

        double availableStress = 0;
        for (var handler : holder.getCapabilitiesFlat(IO.IN, this)) {
            availableStress += handler.getTotalContentAmount();
        }

        return Math.min(limit, GTMath.saturatedCast((long) (availableStress / recipeStress)));
    }

    @Override
    public int limitMaxParallelByOutput(IRecipeCapabilityHolder holder, GTRecipe recipe, int maxMultiplier,
                                        boolean tick) {
        if (!holder.hasCapabilityProxies()) return 0;
        var outputs = (tick ? recipe.tickOutputs : recipe.outputs).get(this);
        if (outputs == null || outputs.isEmpty()) return maxMultiplier;

        float recipeStress = 0f;
        for (Content content : outputs) {
            recipeStress += of(content.content);
        }
        if (recipeStress <= 0f) return maxMultiplier;

        double maxCapacity = 0;
        for (var handler : holder.getCapabilitiesFlat(IO.OUT, this)) {
            maxCapacity += handler.getTotalContentAmount();
        }

        return Math.min(maxMultiplier, GTMath.saturatedCast((long) (maxCapacity / recipeStress)));
    }

    @Override
    public void addXEIInfo(UIElement group, int xOffset, GTRecipe recipe, List<Content> contents, boolean perTick,
                           boolean isInput, MutableInt yOffset, int minTier, int currentTier) {
        float stress = 0f;
        for (int i = 0; i < contents.size(); i++) {
            stress += StressRecipeCapability.CAP.of(contents.get(i).getContent());
        }
        String key = isInput ? "gtceu.recipe.stress_in" : "gtceu.recipe.stress_out";
        var label = new Label();
        label.setText(LocalizationUtils.format(key, FormattingUtil.formatNumbers(stress)), false);
        int x = 3 - xOffset;
        int y = yOffset.addAndGet(10);
        label.layout(layout -> layout.positionType(TaffyPosition.ABSOLUTE).left(x).top(y));
        group.addChild(label);
    }
}
