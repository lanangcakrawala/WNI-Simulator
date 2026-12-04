package com.Kelompok4.wni.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Pool;

/**
 * Abstract base class untuk seluruh objek jatuh dengan Template Method Pattern.
 * Mendefinisikan kerangka tetap untuk inisialisasi, siklus jatuh setiap frame, dan reset pool.
 */
public abstract class FallingObject implements Pool.Poolable {

    // Menentukan perubahan saldo untuk setiap jenis objek
    public enum Type {

        // Objek yang menambah saldo
        SALARY(50000),
        BONUS(100000),

        // Objek yang mengurangi saldo
        TAX(-300000),
        JUDOL(-1000000);

        private final int balanceChange;

        Type(int balanceChange) {
            this.balanceChange = balanceChange;
        }

        // Mengambil perubahan saldo dari jenis objek
        public int getBalanceChange() {
            return balanceChange;
        }
    }

    private final Rectangle bounds = new Rectangle();

    private float speed;

    /**
     * Template method untuk menginisialisasi instance yang diperoleh dari Object Pool.
     */
    public final void init(
        float x,
        float y,
        float size,
        float baseSpeed
    ) {
        bounds.set(x, y, size, size);
        this.speed = Math.max(0f, baseSpeed) * getSpeedMultiplier();
        onInit();
    }

    /**
     * Template method untuk kerangka perilaku gerak objek jatuh setiap frame.
     */
    public final void update(float delta) {
        if (delta <= 0f) {
            return;
        }

        beforeFall(delta);
        fall(delta);
        afterFall(delta);
    }

    // Hook opsional sebelum objek bergerak jatuh
    protected void beforeFall(float delta) {
    }

    // Langkah utama pergerakan jatuh vertikal
    protected void fall(float delta) {
        bounds.y -= speed * delta;
    }

    // Hook opsional setelah objek bergerak jatuh
    protected void afterFall(float delta) {
    }

    // Hook opsional saat inisialisasi objek
    protected void onInit() {
    }

    // Hook opsional saat objek dikembalikan ke pool
    protected void onReset() {
    }

    // Pengali kecepatan khusus per jenis objek jatuh
    protected abstract float getSpeedMultiplier();

    // Identitas jenis objek jatuh
    public abstract Type getType();

    public Rectangle getBounds() {
        return bounds;
    }

    public float getSpeed() {
        return speed;
    }

    public boolean isOutOfScreen() {
        return bounds.y + bounds.height < 0;
    }

    /**
     * Template method yang dipanggil otomatis ketika instance dikembalikan ke Object Pool.
     */
    @Override
    public final void reset() {
        bounds.set(0, 0, 0, 0);
        speed = 0f;
        onReset();
    }
}
