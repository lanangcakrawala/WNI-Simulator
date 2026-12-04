package com.Kelompok4.wni.entities;

/**
 * Objek jatuh bertipe JUDOL (pengurang saldo besar, jatuh paling cepat).
 */
public class JudolObject extends FallingObject {

    @Override
    public Type getType() {
        return Type.JUDOL;
    }

    @Override
    protected float getSpeedMultiplier() {
        return 1.25f;
    }
}
