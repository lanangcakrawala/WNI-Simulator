package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Menyimpan snapshot kondisi sesi permainan untuk Memento Pattern
public class GameSessionMemento {

    // Menyimpan data posisi, ukuran, kecepatan, dan tipe satu objek jatuh
    public static class FallingObjectSnapshot {
        public final float x;
        public final float y;
        public final float size;
        public final float speed;
        public final FallingObject.Type type;

        // Menginisialisasi snapshot objek jatuh
        public FallingObjectSnapshot(float x, float y, float size, float speed, FallingObject.Type type) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.speed = speed;
            this.type = type;
        }
    }

    private final float elapsedTime;
    private final int balance;
    private final int score;
    private final List<FallingObjectSnapshot> activeObjects;

    // Membuat snapshot dari waktu, saldo, skor, dan daftar objek jatuh aktif
    public GameSessionMemento(
        float elapsedTime,
        int balance,
        int score,
        Array<FallingObject> objects,
        float defaultFallSpeed
    ) {
        this.elapsedTime = Math.max(0f, elapsedTime);
        this.balance = balance;
        this.score = score;

        // Menyalin data setiap objek jatuh yang masih aktif
        List<FallingObjectSnapshot> snapshots = new ArrayList<>();
        if (objects != null) {
            for (int i = 0; i < objects.size; i++) {
                FallingObject obj = objects.get(i);
                if (obj != null && obj.getType() != null && obj.getBounds() != null) {
                    Rectangle b = obj.getBounds();
                    snapshots.add(new FallingObjectSnapshot(
                        b.x, b.y, b.width, defaultFallSpeed, obj.getType()
                    ));
                }
            }
        }
        this.activeObjects = Collections.unmodifiableList(snapshots);
    }

    // Mengambil total waktu tersimpan
    public float getElapsedTime() {
        return elapsedTime;
    }

    // Mengambil saldo tersimpan
    public int getBalance() {
        return balance;
    }

    // Mengambil skor tersimpan
    public int getScore() {
        return score;
    }

    // Mengambil daftar snapshot objek jatuh aktif
    public List<FallingObjectSnapshot> getActiveObjects() {
        return activeObjects;
    }
}
