package com.gregtechceu.gtceu.utils.constraints;

import com.gregtechceu.gtceu.GTCEu;

import lombok.Getter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Constraint<O extends IConstrainable<C>, C> implements IConstraintPart<O, C> {

    private final Relation relation;
    @Getter
    private final Set<IConstraintPart<O, C>> parts;

    public Constraint(Relation relation, Set<IConstraintPart<O, C>> parts) {
        this.relation = relation;
        this.parts = parts;

        validifyConstraint();
    }

    /**
     * Initializes a constraint with an empty {@link HashSet} for its parts
     * 
     * @param relation The type of logical relation these parts should have to each other
     */
    public Constraint(Relation relation) {
        this.relation = relation;
        this.parts = new HashSet<>();
    }

    public void addPart(IConstraintPart<O, C> part) {
        this.parts.add(part);
        validifyConstraint();
    }

    public void addParts(Set<IConstraintPart<O, C>> parts) {
        this.parts.addAll(parts);
        validifyConstraint();
    }

    public boolean isEmpty() {
        return this.parts.isEmpty();
    }

    public static <O extends IConstrainable<C>, C> Constraint<O, C> of(Relation r, C... parts) {
        Constraint<O, C> constraint = new Constraint<>(r, new HashSet<>());
        for (C part : parts) {
            constraint.addPart(ConstraintAtom.of(part));
        }
        return constraint;
    }

    public void mergeConstraint(Constraint<O, C> other) {
        if (other.relation != this.relation) {
            GTCEu.LOGGER.warn("Attempting to merge constraints with differing relations");
            return;
        }

        this.addParts(other.getParts());
    }

    /**
     * This method returns the necessary values for a constraint.
     *
     * <p>
     * This does not mean a constraint will always be satisfied with only these values,
     * but rather that without these, it will never be.
     * </p>
     *
     * @return A set of the necessary values
     */
    public Set<C> getNecessaryValues() {
        Set<C> necessaryValues = new HashSet<>();

        parts.forEach(p -> {
            if (p instanceof Constraint<O, C> c && c.relation != Relation.AND) return;
            necessaryValues.addAll(p.getNecessaryValues());
        });

        return necessaryValues;
    }

    private void validifyConstraint() {
        if (relation == Relation.NOT && parts.size() > 1) {
            throw new IllegalStateException("Constraint of type NOT is not allowed to have > 1 parts");
        }
    }

    @Override
    public boolean verifyConstraint(O param) {
        return switch (relation) {
            case OR -> parts.stream()
                    .anyMatch(part -> part.verifyConstraint(param));
            case AND -> parts.stream()
                    .allMatch(part -> part.verifyConstraint(param));
            case XOR -> parts.stream()
                    .filter(p -> p.verifyConstraint(param))
                    .count() == 1;
            case NOT -> parts.stream()
                    .noneMatch(part -> part.verifyConstraint(param));
        };
    }

    @Override
    public String toString() {
        if (parts.isEmpty()) return "Empty constraint";

        String symbol = relation.toString();
        StringBuilder result = new StringBuilder("(");
        for (IConstraintPart<O, C> part : parts) {
            if (!result.toString().equals("(")) result.append(' ').append(symbol).append(' ');
            result.append(part);
        }
        result.append(")");

        return result.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        Constraint<?, ?> that = (Constraint<?, ?>) o;

        return relation == that.relation && Objects.equals(parts, that.parts);
    }

    @Override
    public int hashCode() {
        return Objects.hash(relation, parts);
    }
}
