package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.utils.GTMath;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.GENERATE_FOIL;

public class WireProperties implements IMaterialProperty {

    @Setter
    @Getter
    private long voltage;

    @Setter
    @Getter
    private int amperage;

    @Setter
    @Getter
    private int lossPerBlock;

    @Setter
    @Getter
    private int superconductorCriticalTemperature;

    @Setter
    @Getter
    private boolean isSuperconductor;

    private static final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
            Set.of(ConstraintAtom.of(PropertyKey.DUST)));

    public Constraint<Material, IMaterialConstraint> getConstraint() {
        return constraint;
    }

    public WireProperties(long voltage, int baseAmperage, int lossPerBlock) {
        this(voltage, baseAmperage, lossPerBlock, false);
    }

    public WireProperties(long voltage, int baseAmperage, int lossPerBlock, boolean isSuperCon) {
        this(voltage, baseAmperage, lossPerBlock, isSuperCon, 0);
    }

    public WireProperties(long voltage, int baseAmperage, int lossPerBlock, boolean isSuperCon,
                          int criticalTemperature) {
        this.voltage = voltage;
        this.amperage = baseAmperage;
        this.lossPerBlock = isSuperCon ? 0 : lossPerBlock;
        this.superconductorCriticalTemperature = isSuperCon ? criticalTemperature : 0;
        this.isSuperconductor = isSuperCon;
    }

    public WireProperties copy() {
        return new WireProperties(voltage, amperage, lossPerBlock, isSuperconductor, superconductorCriticalTemperature);
    }

    /**
     * Default values constructor
     */
    public WireProperties() {
        this(8, 1, 1, false);
    }

    @Override
    public void ensureAdditions(MaterialProperties properties) {
        if (!properties.hasProperty(PropertyKey.INGOT)) return;

        // Ensure all Materials with Cables and voltage tier IV or above have a Foil for recipe generation
        Material thisMaterial = properties.getMaterial();
        if (thisMaterial == null) return;

        if (!isSuperconductor && voltage >= GTValues.V[GTValues.IV] && !thisMaterial.hasFlag(GENERATE_FOIL)) {
            thisMaterial.addFlags(GENERATE_FOIL);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WireProperties that)) return false;
        return voltage == that.voltage &&
                amperage == that.amperage &&
                lossPerBlock == that.lossPerBlock &&
                superconductorCriticalTemperature == that.superconductorCriticalTemperature &&
                isSuperconductor == that.isSuperconductor;
    }

    @Override
    public int hashCode() {
        return GTMath.hashLongs(voltage, amperage, lossPerBlock);
    }
}
