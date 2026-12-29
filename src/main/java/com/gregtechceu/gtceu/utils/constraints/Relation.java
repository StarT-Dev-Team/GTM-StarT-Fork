package com.gregtechceu.gtceu.utils.constraints;

public enum Relation {

    OR("|"),
    AND("&"),
    XOR("^"),
    NOT("!");

    private final String symbol;

    Relation(String symbol) {
        this.symbol = symbol;
    }

    @Override
    public String toString() {
        return symbol;
    }
}
