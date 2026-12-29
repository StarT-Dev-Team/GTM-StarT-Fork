package com.gregtechceu.gtceu.api.data.chemical.material.properties;

import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import java.util.Set;
import java.util.stream.Collectors;

public interface IMaterialProperty {

    default Constraint<Material, IMaterialConstraint> getConstraint() {
        return new Constraint<>(Relation.AND);
    }

    /**
     * Some properties have specific requirements regarding their attributes
     */
    default void ensureAdditions(MaterialProperties properties) {}

    @SuppressWarnings("unchecked cast") // PropertyKey<?> is of type PropertyKey<T extends IMaterialProperty>
    default void ensureConstraint(MaterialProperties materialProperties) {
        Set<IMaterialConstraint> values = getConstraint().getNecessaryValues();
        Material thisMaterial = materialProperties.getMaterial();

        Set<PropertyKey<IMaterialProperty>> neededProperties = values.stream()
                .filter(c -> c instanceof PropertyKey<?>)
                .map(c -> (PropertyKey<IMaterialProperty>) c)
                .collect(Collectors.toSet());

        neededProperties.forEach(materialProperties::ensureSet);

        ensureAdditions(materialProperties);

        if (thisMaterial == null) return;

        Set<MaterialFlag> neededFlags = values.stream()
                .filter(c -> c instanceof MaterialFlag)
                .map(c -> (MaterialFlag) c)
                .collect(Collectors.toSet());

        neededFlags.forEach(thisMaterial::addFlags);
    }

    default boolean verifyConstraint(Material material) {
        return getConstraint().verifyConstraint(material) || getConstraint().isEmpty();
    }
}
