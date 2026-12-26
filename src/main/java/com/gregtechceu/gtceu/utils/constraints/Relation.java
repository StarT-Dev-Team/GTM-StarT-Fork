package com.gregtechceu.gtceu.utils.constraints;

public enum Relation {

    SINGLE(""),
    OR("|"),
    AND("&"),
    XOR("^");

    private final String symbol;

    Relation(String symbol) {
        this.symbol = symbol;
    }

    @Override
    public String toString() {
        return symbol;
    }
}
