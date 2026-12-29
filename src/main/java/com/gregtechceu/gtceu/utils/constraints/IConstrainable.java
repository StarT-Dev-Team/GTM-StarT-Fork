package com.gregtechceu.gtceu.utils.constraints;

public interface IConstrainable<C> {

    boolean satisfiesConstraint(C param);

    String toString();
}
