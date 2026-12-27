package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import java.util.Set;

public class WoodProperty implements IMaterialProperty {

    private static final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
            Set.of(ConstraintAtom.of(PropertyKey.DUST)));

    public Constraint<Material, IMaterialConstraint> getConstraint() {
        return constraint;
    }
}
