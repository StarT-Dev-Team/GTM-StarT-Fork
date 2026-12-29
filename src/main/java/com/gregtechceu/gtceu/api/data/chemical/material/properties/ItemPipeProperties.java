package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

public class ItemPipeProperties implements IMaterialProperty {

    /**
     * Items will try to take the path with the lowest priority
     */
    @Setter
    @Getter
    private int priority;

    /**
     * rate in stacks per sec
     */
    @Setter
    @Getter
    private float transferRate;

    private static final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
            Set.of(ConstraintAtom.ofNot(PropertyKey.FLUID_PIPE), new Constraint<>(Relation.OR,
                    Set.of(ConstraintAtom.of(PropertyKey.INGOT), ConstraintAtom.of(PropertyKey.WOOD)))));

    public Constraint<Material, IMaterialConstraint> getConstraint() {
        return constraint;
    }

    public ItemPipeProperties(int priority, float transferRate) {
        this.priority = priority;
        this.transferRate = transferRate;
    }

    /**
     * Default property constructor.
     */
    public ItemPipeProperties() {
        this(1, 0.25f);
    }

    @Override
    public void ensureAdditions(MaterialProperties properties) {
        if (!properties.hasProperty(PropertyKey.WOOD)) properties.ensureSet(PropertyKey.INGOT, true);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemPipeProperties that = (ItemPipeProperties) o;
        return priority == that.priority && Float.compare(that.transferRate, transferRate) == 0;
    }

    @Override
    public int hashCode() {
        return GTMath.hashInts(priority, Float.hashCode(transferRate));
    }

    @Override
    public String toString() {
        return "ItemPipeProperties{" +
                "priority=" + priority +
                ", transferRate=" + transferRate +
                '}';
    }
}
