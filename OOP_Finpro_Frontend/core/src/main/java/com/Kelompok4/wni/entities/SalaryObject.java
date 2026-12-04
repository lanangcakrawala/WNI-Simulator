package com.Kelompok4.wni.entities;

/**
 * Objek jatuh bertipe SALARY (penambah saldo standar).
 */
public class SalaryObject extends FallingObject {

    @Override
    public Type getType() {
        return Type.SALARY;
    }

    @Override
    protected float getSpeedMultiplier() {
        return 1.0f;
    }
}
