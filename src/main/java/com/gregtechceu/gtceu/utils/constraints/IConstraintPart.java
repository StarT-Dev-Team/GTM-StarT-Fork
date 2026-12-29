package com.gregtechceu.gtceu.utils.constraints;

import java.util.Set;

public interface IConstraintPart<O extends IConstrainable<C>, C> {

    boolean verifyConstraint(O param);

    String toString();

    Set<C> getNecessaryValues();
}
