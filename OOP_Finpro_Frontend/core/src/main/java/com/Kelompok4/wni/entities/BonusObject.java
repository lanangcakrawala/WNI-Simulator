package com.Kelompok4.wni.entities;

/**
 * Objek jatuh bertipe BONUS (penambah saldo besar, jatuh sedikit lebih cepat).
 */
public class BonusObject extends FallingObject {

    @Override
    public Type getType() {
        return Type.BONUS;
    }

    @Override
    protected float getSpeedMultiplier() {
        return 1.15f;
    }
}
