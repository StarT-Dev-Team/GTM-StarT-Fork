package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.data.recipe.misc.alloyblast.AlloyBlastRecipeProducer;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import net.minecraft.world.level.material.Fluid;

import com.google.common.base.Preconditions;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.function.Supplier;

public class AlloyBlastProperty implements IMaterialProperty {

    /**
     * Internal material fluid field
     */
    private Supplier<? extends Fluid> fluidSupplier;
    @Getter
    private int temperature;

    @Getter
    @Setter
    @NotNull
    private AlloyBlastRecipeProducer recipeProducer = AlloyBlastRecipeProducer.DEFAULT_PRODUCER;

    private static final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
            Set.of(ConstraintAtom.of(PropertyKey.BLAST), ConstraintAtom.of(PropertyKey.FLUID)));

    public Constraint<Material, IMaterialConstraint> getConstraint() {
        return constraint;
    }

    public AlloyBlastProperty(int temperature) {
        this.temperature = temperature;
    }

    @Override
    public void ensureAdditions(MaterialProperties properties) {
        this.temperature = properties.getProperty(PropertyKey.BLAST).getBlastTemperature();
    }

    /**
     * internal usage only
     */
    public void setFluid(@NotNull Supplier<? extends Fluid> materialFluid) {
        Preconditions.checkNotNull(materialFluid);
        this.fluidSupplier = materialFluid;
    }

    public Fluid getFluid() {
        return fluidSupplier.get();
    }

    public void setTemperature(int fluidTemperature) {
        Preconditions.checkArgument(fluidTemperature > 0, "Invalid temperature");
        this.temperature = fluidTemperature;
    }
}
