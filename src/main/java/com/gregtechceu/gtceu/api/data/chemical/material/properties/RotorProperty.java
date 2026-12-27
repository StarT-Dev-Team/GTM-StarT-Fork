package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import lombok.Getter;

import java.util.Set;

public class RotorProperty implements IMaterialProperty {

    /**
     * Power of rotors made from this Material.
     * <p>
     * Default:
     */
    @Getter
    private int power;

    /**
     * Attack damage of rotors made from this Material
     * <p>
     * Default:
     */
    @Getter
    private float damage;

    /**
     * Durability of rotors made from this Material.
     * <p>
     * Default:
     */
    @Getter
    private int durability;
    /**
     * Efficiency of rotors made from this Material
     * <p>
     * Default:
     */
    @Getter
    private int efficiency;

    private static final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
            Set.of(ConstraintAtom.of(PropertyKey.INGOT)));

    public Constraint<Material, IMaterialConstraint> getConstraint() {
        return constraint;
    }

    public RotorProperty(int power, int efficiency, float damage, int durability) {
        this.power = power;
        this.efficiency = efficiency;
        this.damage = damage;
        this.durability = durability;
    }

    public void setPower(int power) {
        if (power <= 0) throw new IllegalArgumentException("Rotor Power must be greater than zero!");
        this.power = power;
    }

    public void setEfficiency(int efficiency) {
        if (efficiency <= 0) throw new IllegalArgumentException("Rotor Efficiency must be greater than zero!");
        this.efficiency = efficiency;
    }

    public void setDamage(int damage) {
        if (damage <= 0) throw new IllegalArgumentException("Rotor Attack Damage must be greater than zero!");
        this.damage = damage;
    }

    public void setDurability(int durability) {
        if (durability <= 0) throw new IllegalArgumentException("Rotor Durability must be greater than zero!");
        this.durability = durability;
    }
}
