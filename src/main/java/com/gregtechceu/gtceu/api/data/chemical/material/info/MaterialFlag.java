package com.gregtechceu.gtceu.api.data.chemical.material.info;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MaterialFlag {

    private static final Set<MaterialFlag> FLAG_REGISTRY = new HashSet<>();

    private final String name;

    private final Set<MaterialFlag> requiredFlags;
    private final Set<MaterialPropertyRequirement> requiredProperties;

    private MaterialFlag(String name, Set<MaterialFlag> requiredFlags,
                         Set<MaterialPropertyRequirement> requiredProperties) {
        this.name = name;
        this.requiredFlags = requiredFlags;
        this.requiredProperties = requiredProperties;
        FLAG_REGISTRY.add(this);
    }

    protected Set<MaterialFlag> verifyFlag(Material material) {
        requiredProperties.forEach(requirement -> {
            if (!requirement.verifyConstraint(material)) {
                GTCEu.LOGGER.warn("Material {} does not have required property {} for flag {}!",
                        material.getUnlocalizedName(), requirement.toString(), this.name);
            }
        });

        Set<MaterialFlag> thisAndDependencies = new HashSet<>(requiredFlags);
        requiredFlags.stream()
                .map(f -> f.verifyFlag(material))
                .forEach(thisAndDependencies::addAll);

        return thisAndDependencies;
    }

    @Override
    public String toString() {
        return this.name;
    }

    public static MaterialFlag getByName(String name) {
        return FLAG_REGISTRY.stream().filter(f -> f.toString().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaterialFlag that = (MaterialFlag) o;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    public static class Builder {

        final String name;

        final Set<MaterialFlag> requiredFlags = new ObjectOpenHashSet<>();
        final Set<MaterialPropertyRequirement> requiredProperties = new ObjectOpenHashSet<>();

        public Builder(String name) {
            this.name = name;
        }

        public Builder requireFlags(MaterialFlag... flags) {
            requiredFlags.addAll(Arrays.asList(flags));
            return this;
        }

        // This method is kept to avoid breaking any legacy code
        @Deprecated
        public Builder requireProps(PropertyKey<?>... propertyKeys) {
            Arrays.asList(propertyKeys).forEach(p -> requiredProperties
                    .add(new MaterialPropertyRequirement(Set.of(p), RequirementRelation.SINGLE)));
            return this;
        }

        public Builder requireProp(PropertyKey<?> propertyKey) {
            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKey), RequirementRelation.SINGLE));
            return this;
        }

        public Builder requireAnyProps(PropertyKey<?>... propertyKeys) {
            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKeys), RequirementRelation.OR));
            return this;
        }

        public Builder requireAllProps(PropertyKey<?>... propertyKeys) {
            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKeys), RequirementRelation.AND));
            return this;
        }

        public Builder requireOneOfProps(PropertyKey<?>... propertyKeys) {
            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKeys), RequirementRelation.XOR));
            return this;
        }

        public MaterialFlag build() {
            return new MaterialFlag(name, requiredFlags, requiredProperties);
        }
    }
}
