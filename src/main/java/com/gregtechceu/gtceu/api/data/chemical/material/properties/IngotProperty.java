package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class IngotProperty implements IMaterialProperty {

    /**
     * Specifies a material into which this material parts turn when heated
     */
    @Getter
    @Setter
    @NotNull
    private Material smeltingInto = GTMaterials.NULL;

    /**
     * Specifies a material into which this material parts turn when heated in arc furnace
     */
    @Getter
    @Setter
    @NotNull
    private Material arcSmeltingInto = GTMaterials.NULL;

    /**
     * Specifies a Material into which this Material Macerates into.
     * <p>
     * Default: this Material.
     */
    @Getter
    @Setter
    @NotNull
    private Material macerateInto = GTMaterials.NULL;

    /**
     * Material which obtained when this material is polarized
     */
    @Getter
    @Setter
    @NotNull
    private Material magneticMaterial = GTMaterials.NULL;

    private static final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
            Set.of(ConstraintAtom.of(PropertyKey.DUST), ConstraintAtom.ofNot(PropertyKey.GEM)));

    public Constraint<Material, IMaterialConstraint> getConstraint() {
        return constraint;
    }

    @Override
    public void ensureAdditions(MaterialProperties properties) {
        boolean safeMaterial = properties.getMaterial() != null;
        if (smeltingInto.isNull() && safeMaterial) smeltingInto = properties.getMaterial();
        else smeltingInto.getProperties().ensureSet(PropertyKey.INGOT, true);

        if (arcSmeltingInto.isNull() && safeMaterial) arcSmeltingInto = properties.getMaterial();
        else arcSmeltingInto.getProperties().ensureSet(PropertyKey.INGOT, true);

        if (macerateInto.isNull() && safeMaterial) macerateInto = properties.getMaterial();
        else macerateInto.getProperties().ensureSet(PropertyKey.INGOT, true);

        if (!magneticMaterial.isNull()) magneticMaterial.getProperties().ensureSet(PropertyKey.INGOT, true);
    }
}
