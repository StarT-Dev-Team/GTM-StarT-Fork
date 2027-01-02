package com.gregtechceu.gtceu.common.recipe.condition;

import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.common.data.GTRecipeConditions;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.machine.kinetic.IKineticMachine;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.network.chat.Component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RPMCondition extends RecipeCondition<RPMCondition> {

    public static final Codec<RPMCondition> CODEC = RecordCodecBuilder
            .create(instance -> RecipeCondition.isReverse(instance)
                    .and(Codec.FLOAT.fieldOf("rpm").forGetter(val -> val.rpm))
                    .apply(instance, RPMCondition::new));

    private float rpm;

    public RPMCondition(boolean isReverse, float rpm) {
        super(isReverse);
        this.rpm = rpm;
    }

    @Override
    public RecipeConditionType<RPMCondition> getType() {
        return GTRecipeConditions.RPM;
    }

    @Override
    public Component getTooltips() {
        return Component.translatable("recipe.condition.rpm.tooltip", FormattingUtil.formatNumbers(rpm));
    }

    @Override
    public boolean testCondition(@NotNull GTRecipe recipe, @NotNull RecipeLogic recipeLogic) {
        if (recipeLogic.machine instanceof IKineticMachine kineticMachine) {
            return kineticMachine.getKineticSpeed() >= rpm;
        }

        if (recipeLogic.machine instanceof IMultiController controller) {
            var info = GTRecipeModifiers.getKineticInputInfo(controller.self());
            return !info.mismatched() && info.rpm() >= rpm;
        }

        return false;
    }

    @Override
    public RPMCondition createTemplate() {
        return new RPMCondition();
    }
}
