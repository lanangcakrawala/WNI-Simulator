package com.Kelompok4.wni.factory;

import com.Kelompok4.wni.entities.BonusObject;
import com.Kelompok4.wni.entities.FallingObject;
import com.Kelompok4.wni.entities.JudolObject;
import com.Kelompok4.wni.entities.SalaryObject;
import com.Kelompok4.wni.entities.TaxObject;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Pool;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

// Mengatur pembuatan dan penggunaan kembali subclass FallingObject berdasarkan tipenya
public class ObjectFactory {

    // Menyimpan Object Pool terpisah untuk setiap tipe FallingObject
    private final Map<FallingObject.Type, Pool<FallingObject>> objectPools;

    // Ukuran objek yang muncul
    private static final float OBJECT_SIZE = 40f;

    // Rentang kecepatan dasar objek jatuh
    private static final float MIN_SPEED = 150f;
    private static final float MAX_SPEED = 250f;

    // Constructor untuk membuat Object Pool tiap subclass FallingObject
    public ObjectFactory() {
        objectPools = new EnumMap<>(FallingObject.Type.class);
        objectPools.put(FallingObject.Type.SALARY, createPool(SalaryObject::new));
        objectPools.put(FallingObject.Type.BONUS, createPool(BonusObject::new));
        objectPools.put(FallingObject.Type.TAX, createPool(TaxObject::new));
        objectPools.put(FallingObject.Type.JUDOL, createPool(JudolObject::new));
    }

    private Pool<FallingObject> createPool(Supplier<FallingObject> creator) {
        return new Pool<FallingObject>(10, 50) {
            @Override
            protected FallingObject newObject() {
                return creator.get();
            }
        };
    }

    // Mengambil dan menginisialisasi FallingObject sesuai tipe yang ditentukan
    public FallingObject obtainObject(
        FallingObject.Type type,
        float x,
        float y,
        float size,
        float baseSpeed
    ) {
        FallingObject.Type resolvedType = type != null ? type : FallingObject.Type.SALARY;
        FallingObject object = objectPools.get(resolvedType).obtain();
        object.init(x, y, size, baseSpeed);
        return object;
    }

    // Membuat objek dengan jenis dan kecepatan acak berdasarkan tingkat kesulitan
    public FallingObject obtainRandomObject(
        float screenWidth,
        float screenHeight,
        float difficultyLevel
    ) {
        difficultyLevel = MathUtils.clamp(difficultyLevel, 0f, 4f);

        float maxX = Math.max(0f, screenWidth - OBJECT_SIZE);
        float x = MathUtils.random(0f, maxX);

        FallingObject.Type type = chooseRandomType(difficultyLevel);

        float speedMultiplier = 1f + (difficultyLevel * 0.15f);
        float baseSpeed = MathUtils.random(MIN_SPEED, MAX_SPEED) * speedMultiplier;

        return obtainObject(type, x, screenHeight, OBJECT_SIZE, baseSpeed);
    }

    private FallingObject.Type chooseRandomType(float difficultyLevel) {
        float salaryChance = 35f - (6.25f * difficultyLevel);
        float bonusChance = 35f - (6.25f * difficultyLevel);
        float taxChance = 15f + (5f * difficultyLevel);

        float randomChance = MathUtils.random() * 100f;

        if (randomChance < salaryChance) {
            return FallingObject.Type.SALARY;
        }
        if (randomChance < salaryChance + bonusChance) {
            return FallingObject.Type.BONUS;
        }
        if (randomChance < salaryChance + bonusChance + taxChance) {
            return FallingObject.Type.TAX;
        }
        return FallingObject.Type.JUDOL;
    }

    // Mengembalikan objek yang sudah tidak digunakan ke Object Pool sesuai tipenya
    public void freeObject(FallingObject object) {
        if (object == null || object.getType() == null) {
            return;
        }

        Pool<FallingObject> pool = objectPools.get(object.getType());
        if (pool != null) {
            pool.free(object);
        }
    }
}
