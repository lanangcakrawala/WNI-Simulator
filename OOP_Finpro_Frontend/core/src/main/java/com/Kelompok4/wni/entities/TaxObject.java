package com.Kelompok4.wni.entities;

/**
 * Objek jatuh bertipe TAX (pengurang saldo).
 */
public class TaxObject extends FallingObject {

    @Override
    public Type getType() {
        return Type.TAX;
    }

    @Override
    protected float getSpeedMultiplier() {
        return 1.05f;
    }
}
