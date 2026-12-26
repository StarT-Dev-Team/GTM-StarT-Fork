package com.gregtechceu.gtceu.api.data.chemical.material.info;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.material.IMaterialConstraint;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.IMaterialProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.utils.constraints.Constraint;
import com.gregtechceu.gtceu.utils.constraints.ConstraintAtom;
import com.gregtechceu.gtceu.utils.constraints.Relation;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class MaterialFlag implements IMaterialConstraint {

    private static final Set<MaterialFlag> FLAG_REGISTRY = new HashSet<>();

    private final String name;

    private final Set<MaterialFlag> requiredFlags;
    private final Set<MaterialPropertyRequirement> requiredProperties;
    private final Constraint<Material, IMaterialConstraint> constraint;

    private MaterialFlag(String name, Set<MaterialFlag> requiredFlags,
                         Set<MaterialPropertyRequirement> requiredProperties,
                         Constraint<Material, IMaterialConstraint> constraint) {
        this.name = name;
        this.requiredFlags = requiredFlags;
        this.requiredProperties = requiredProperties;
        this.constraint = constraint;
        FLAG_REGISTRY.add(this);
    }

    protected Set<MaterialFlag> findNecessaryFlags() {
        Set<IMaterialConstraint> necessities = constraint.getNecessaryValues();

        return necessities.stream()
                .filter(n -> n instanceof MaterialFlag)
                .map(n -> (MaterialFlag) n)
                .collect(Collectors.toSet());
    }

    @SuppressWarnings("unchecked cast") // PropertyKey<?> is of type PropertyKey<T extends IMaterialProperty>
    protected Set<PropertyKey<IMaterialProperty>> findNecessaryProperties() {
        Set<IMaterialConstraint> necessities = constraint.getNecessaryValues();

        return necessities.stream()
                .filter(n -> n instanceof PropertyKey<?>)
                .map(n -> (PropertyKey<IMaterialProperty>) n)
                .collect(Collectors.toSet());
    }

    protected boolean verifyFlagExperimental(Material material) {
        if (!constraint.verifyConstraint(material)) {
            GTCEu.LOGGER.warn(
                    "[Constraint Testing] Broken Constraint: Material {} does not satisfy the constraint {} for the flag {}!",
                    material.getUnlocalizedName(), constraint.toString(), this.name);
            return false;
        }
        return true;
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

        boolean wrong = thisAndDependencies.stream().anyMatch(f -> !material.hasFlag(f));

        if (wrong) {
            Set<MaterialFlag> extraFlags = thisAndDependencies.stream()
                    .filter(f -> !material.hasFlag(f))
                    .collect(Collectors.toSet());

            GTCEu.LOGGER.warn("""
                    [Constraint Testing] Dependencies for material {} have additional flags
                    These are: {}
                    The constraint is {} for the flag {}""",
                    material.getUnlocalizedName(), extraFlags, constraint, this.name);
        }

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
        final Constraint<Material, IMaterialConstraint> constraint = new Constraint<>(Relation.AND,
                new ObjectOpenHashSet<>());

        public Builder(String name) {
            this.name = name;
        }

        // This method is kept to avoid breaking any legacy code
        @Deprecated
        public Builder requireFlags(MaterialFlag... flags) {
            requiredFlags.addAll(Arrays.asList(flags));
            return this;
        }

        public Builder requireFlag(MaterialFlag flag) {
            constraint.addPart(new ConstraintAtom<>(flag));
            if (!flag.constraint.isEmpty()) constraint.mergeConstraint(flag.constraint);

            requiredFlags.add(flag);
            return this;
        }

        public Builder requireAnyFlags(MaterialFlag... flags) {
            Constraint<Material, IMaterialConstraint> subConstraint = new Constraint<>(Relation.OR,
                    new ObjectOpenHashSet<>());
            for (MaterialFlag flag : flags) {
                if (flag.constraint.isEmpty()) subConstraint.addPart(new ConstraintAtom<>(flag));
                else {
                    Constraint<Material, IMaterialConstraint> dependency = new Constraint<>(Relation.AND,
                            new ObjectOpenHashSet<>());
                    dependency.addParts(flag.constraint.getParts());
                    dependency.addPart(new ConstraintAtom<>(flag));
                    subConstraint.addPart(dependency);
                }
            }
            constraint.addPart(subConstraint);

            requiredFlags.addAll(Arrays.asList(flags));
            return this;
        }

        public Builder requireAllFlags(MaterialFlag... flags) {
            for (MaterialFlag flag : flags) {
                if (!flag.constraint.isEmpty()) constraint.addParts(flag.constraint.getParts());
                constraint.addPart(new ConstraintAtom<>(flag));
            }

            requiredFlags.addAll(Arrays.asList(flags));
            return this;
        }

        public Builder requireOneOfFlags(MaterialFlag... flags) {
            Constraint<Material, IMaterialConstraint> subConstraint = new Constraint<>(Relation.XOR,
                    new ObjectOpenHashSet<>());
            for (MaterialFlag flag : flags) {
                if (flag.constraint.isEmpty()) subConstraint.addPart(new ConstraintAtom<>(flag));
                else {
                    Constraint<Material, IMaterialConstraint> dependency = new Constraint<>(Relation.AND,
                            new ObjectOpenHashSet<>());
                    dependency.addParts(flag.constraint.getParts());
                    dependency.addPart(new ConstraintAtom<>(flag));
                    subConstraint.addPart(dependency);
                }
            }
            constraint.addPart(subConstraint);

            requiredFlags.addAll(Arrays.asList(flags));
            return this;
        }

        // This method is kept to avoid breaking any legacy code
        @Deprecated
        public Builder requireProps(PropertyKey<?>... propertyKeys) {
            for (PropertyKey<?> p : propertyKeys) constraint.addPart(new ConstraintAtom<>(p));

            Arrays.asList(propertyKeys).forEach(p -> requiredProperties
                    .add(new MaterialPropertyRequirement(Set.of(p), Relation.SINGLE)));
            return this;
        }

        public Builder requireProp(PropertyKey<?> propertyKey) {
            constraint.addPart(new ConstraintAtom<>(propertyKey));

            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKey), Relation.SINGLE));
            return this;
        }

        public Builder requireAnyProps(PropertyKey<?>... propertyKeys) {
            Constraint<Material, IMaterialConstraint> subConstraint = new Constraint<>(Relation.OR,
                    new ObjectOpenHashSet<>());
            for (PropertyKey<?> p : propertyKeys) subConstraint.addPart(new ConstraintAtom<>(p));
            constraint.addPart(subConstraint);

            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKeys), Relation.OR));
            return this;
        }

        public Builder requireAllProps(PropertyKey<?>... propertyKeys) {
            for (PropertyKey<?> p : propertyKeys) constraint.addPart(new ConstraintAtom<>(p));

            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKeys), Relation.AND));
            return this;
        }

        public Builder requireOneOfProps(PropertyKey<?>... propertyKeys) {
            Constraint<Material, IMaterialConstraint> subConstraint = new Constraint<>(Relation.XOR,
                    new ObjectOpenHashSet<>());
            for (PropertyKey<?> p : propertyKeys) subConstraint.addPart(new ConstraintAtom<>(p));
            constraint.addPart(subConstraint);

            requiredProperties.add(new MaterialPropertyRequirement(Set.of(propertyKeys), Relation.XOR));
            return this;
        }

        public Builder requireConstraint(Constraint<Material, IMaterialConstraint> subConstraint) {
            constraint.addPart(subConstraint);

            return this;
        }

        public MaterialFlag build() {
            // GTCEu.LOGGER.info("""
            // [Constraint testing] for {}:
            // required properties: {}
            // constraint: {}""", name, requiredProperties, constraint);
            return new MaterialFlag(name, requiredFlags, requiredProperties, constraint);
        }
    }
}
