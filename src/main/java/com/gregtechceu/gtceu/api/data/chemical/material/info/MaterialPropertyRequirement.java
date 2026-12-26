package com.gregtechceu.gtceu.api.data.chemical.material.info;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class MaterialPropertyRequirement {

    private final Set<PropertyKey<?>> requiredProperties;
    private final Relation variation;

    public MaterialPropertyRequirement(Set<PropertyKey<?>> requiredProperties, Relation variation) {
        this.requiredProperties = requiredProperties;
        this.variation = variation;

        if (Relation.SINGLE.equals(variation)) {
            if (requiredProperties.size() != 1)
                GTCEu.LOGGER.warn("SINGLE property requirement has multiple properties: {}", requiredProperties);
        }
    }

    public boolean verifyConstraint(Material material) {
        switch (variation) {
            case OR -> {
                return requiredProperties.stream().anyMatch(material::hasProperty);
            }
            case AND, SINGLE -> {
                return requiredProperties.stream().allMatch(material::hasProperty);
            }
            case XOR -> {
                AtomicInteger matches = new AtomicInteger();
                requiredProperties.forEach(p -> {
                    if (material.hasProperty(p)) matches.getAndIncrement();
                });
                return matches.get() == 1;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return "requirement {" + variation + requiredProperties + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        MaterialPropertyRequirement that = (MaterialPropertyRequirement) o;

        return Objects.equals(requiredProperties, that.requiredProperties) && variation == that.variation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(requiredProperties, variation);
    }
}
