package com.gregtechceu.gtceu.utils.constraints;

import com.gregtechceu.gtceu.GTCEu;

import java.util.Objects;
import java.util.Set;

public class ConstraintAtom<O extends IConstrainable<C>, C> implements IConstraintPart<O, C> {

    private final C value;

    public ConstraintAtom(C value) {
        this.value = value;
    }

    public static <O extends IConstrainable<C>, C> ConstraintAtom<O, C> of(C value) {
        return new ConstraintAtom<>(value);
    }

    @Override
    public boolean verifyConstraint(O param) {
        if (param == null) {
            GTCEu.LOGGER.info("Failed constraint with null: {}", this);
            return false;
        }
        return param.satisfiesConstraint(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }

    @Override
    public Set<C> getNecessaryValues() {
        return Set.of(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ConstraintAtom<?, ?> that = (ConstraintAtom<?, ?>) o;

        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
