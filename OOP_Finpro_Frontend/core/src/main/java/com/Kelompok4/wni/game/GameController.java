package com.Kelompok4.wni.game;

import com.Kelompok4.wni.entities.FallingObject;
import com.Kelompok4.wni.entities.Player;
import com.Kelompok4.wni.factory.ObjectFactory;
import com.Kelompok4.wni.managers.CollisionEffectStrategy;
import com.Kelompok4.wni.managers.CollisionManager;
import com.Kelompok4.wni.managers.GameSessionMemento;
import com.Kelompok4.wni.managers.ScoreManager;
import com.badlogic.gdx.utils.Array;

// Mengatur alur utama gameplay dan koordinasi komponen permainan
public class GameController {

    // Menyimpan total waktu permainan
    private float elapsedTime;

    // Menghitung waktu menuju spawn berikutnya
    private float spawnTimer;

    // Interval awal kemunculan gelombang objek
    private static final float BASE_SPAWN_INTERVAL = 1.5f;

    // Interval spawn tercepat
    private static final float MIN_SPAWN_INTERVAL = 0.7f;

    // Setiap 30 detik tingkat kesulitan meningkat
    private static final float DIFFICULTY_STEP_SECONDS = 30f;

    // Jumlah objek yang muncul dalam satu gelombang
    private static final int OBJECTS_PER_WAVE = 3;

    // Menyimpan perilaku state permainan saat ini.
    private GameStateHandler currentState;

    // Menyimpan objek pemain
    private Player player;

    // Menyimpan seluruh objek yang sedang aktif
    private final Array<FallingObject> fallingObjects;

    // Menampung objek yang akan dikembalikan ke Object Pool
    private final Array<FallingObject> objectsToRecycle;

    // Mengatur pembuatan dan penggunaan kembali objek
    private final ObjectFactory objectFactory;

    // Mengatur pemeriksaan tabrakan
    private final CollisionManager collisionManager;

    // Mengatur saldo dan skor permainan
    private final ScoreManager scoreManager;


    // Constructor untuk menginisialisasi komponen permainan
    public GameController(ObjectFactory objectFactory) {

        elapsedTime = 0f;
        spawnTimer = 0f;

        // Memulai permainan menggunakan PlayingState.
        currentState = new PlayingState();

        // Menghubungkan ObjectFactory
        this.objectFactory = objectFactory;

        // Membuat kumpulan objek aktif dan objek daur ulang
        fallingObjects = new Array<>();
        objectsToRecycle = new Array<>();

        // Membuat pengelola tabrakan dan saldo
        collisionManager = new CollisionManager();
        scoreManager = new ScoreManager();
    }

    // Mengatur strategi efek tabrakan (Strategy Pattern)
    public void setCollisionEffectStrategy(CollisionEffectStrategy strategy) {
        collisionManager.setEffectStrategy(strategy);
    }

    // Mengambil pengelola saldo dan skor
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    // Meneruskan proses update kepada state yang sedang aktif.
    public void update(
        float delta,
        float screenWidth,
        float screenHeight
    ) {

        if (currentState != null) {
            currentState.update(
                this,
                delta,
                screenWidth,
                screenHeight
            );
        }
    }

    // Mengubah state permainan.
    private void changeState(GameStateHandler newState) {

        if (newState != null) {
            currentState = newState;
        }
    }

    // Menjalankan logika gameplay ketika state PLAYING aktif.
    void updatePlaying(
        float delta,
        float screenWidth,
        float screenHeight
    ) {

        // Mengabaikan delta yang tidak valid.
        if (delta <= 0f) {
            return;
        }

        // Membatasi delta maksimal sebesar 0,05 detik.
        delta = Math.min(delta, 0.05f);

        // Menghitung total waktu permainan.
        elapsedTime += delta;

        // Menghitung tingkat kesulitan berdasarkan waktu bermain.
        float difficultyLevel = Math.min(
            elapsedTime / DIFFICULTY_STEP_SECONDS,
            4f
        );

        // Menghitung interval spawn berdasarkan kesulitan.
        float currentSpawnInterval = Math.max(
            MIN_SPAWN_INTERVAL,
            BASE_SPAWN_INTERVAL - (difficultyLevel * 0.2f)
        );

        // Menghitung waktu menuju spawn berikutnya.
        spawnTimer = Math.min(
            spawnTimer + delta,
            currentSpawnInterval
        );

        // Membuat maksimal satu gelombang objek dalam satu frame.
        if (spawnTimer >= currentSpawnInterval) {

            spawnWave(
                screenWidth,
                screenHeight,
                difficultyLevel
            );

            spawnTimer = 0f;
        }

        // Memperbarui seluruh objek yang sedang aktif.
        for (FallingObject object : fallingObjects) {
            object.update(delta);
        }

        // Memeriksa tabrakan dan objek yang keluar layar.
        if (player != null) {

            collisionManager.checkCollisions(
                player,
                fallingObjects,
                scoreManager,
                objectsToRecycle
            );

            // Mengembalikan objek yang tidak digunakan ke Object Pool.
            for (FallingObject object : objectsToRecycle) {
                objectFactory.freeObject(object);
            }

            objectsToRecycle.clear();
        }

        // Berpindah ke GameOverState ketika saldo habis.
        if (scoreManager.isGameOver()) {
            changeState(new GameOverState());
        }
    }



    // Membuat beberapa objek muncul secara bersamaan

    private void spawnWave(
        float screenWidth,
        float screenHeight,
        float difficultyLevel
    ) {

        // Membuat tiga objek dengan posisi X yang acak.
        for (int i = 0; i < OBJECTS_PER_WAVE; i++) {

            // Mengambil objek dari ObjectFactory.
            FallingObject newObject =
                objectFactory.obtainRandomObject(
                    screenWidth,
                    screenHeight,
                    difficultyLevel
                );

            // Memasukkan objek ke daftar objek aktif.
            fallingObjects.add(newObject);
        }
    }



    // Menghubungkan objek Player ke GameController
    public void setPlayer(Player player) {
        this.player = player;
    }

    // Mengambil objek Player
    public Player getPlayer() {
        return player;
    }

    // Mengambil daftar objek aktif untuk proses render
    public Array<FallingObject> getFallingObjects() {
        return fallingObjects;
    }

    // Mengambil total waktu permainan
    public float getElapsedTime() {
        return elapsedTime;
    }

    // Mengembalikan waktu permainan dari data yang tersimpan.
    public void restoreElapsedTime(float savedElapsedTime) {

        // Memastikan waktu yang diterima valid.
        if (Float.isNaN(savedElapsedTime)
            || Float.isInfinite(savedElapsedTime)
            || savedElapsedTime < 0f) {

            return;
        }

        // Mengembalikan total waktu permainan.
        elapsedTime = savedElapsedTime;

        // Mengatur ulang timer spawn.
        spawnTimer = 0f;
    }

    // Mengambil saldo pemain
    public int getBalance() {
        return scoreManager.getBalance();
    }

    // Mengambil saldo tertinggi pemain selama sesi bermain
    public int getHighestBalance() {
        return scoreManager.getHighestBalance();
    }

    // Mengambil saldo dalam format rupiah
    public String getFormattedBalance() {
        return scoreManager.getFormattedBalance();
    }

    // Mengambil jumlah objek yang berhasil ditangkap
    public int getScore() {
        return scoreManager.getScore();
    }

    // Mengembalikan saldo dan skor pemain.
    public void restoreBalanceAndScore(
        int savedBalance,
        int savedScore
    ) {
        scoreManager.restoreProgress(
            savedBalance,
            savedScore
        );

        if (scoreManager.isGameOver()) {
            changeState(new GameOverState());
        } else {
            changeState(new PlayingState());
        }
    }

    // Mengembalikan saldo, saldo tertinggi, dan skor pemain.
    public void restoreBalanceAndScore(
        int savedBalance,
        int savedHighestBalance,
        int savedScore
    ) {
        scoreManager.restoreProgress(
            savedBalance,
            savedHighestBalance,
            savedScore
        );

        if (scoreManager.isGameOver()) {
            changeState(new GameOverState());
        } else {
            changeState(new PlayingState());
        }
    }

    // Membuat snapshot sesi permainan termasuk posisi objek jatuh (Memento Pattern)
    public GameSessionMemento createSessionMemento(float defaultFallSpeed) {
        return new GameSessionMemento(
            elapsedTime,
            scoreManager.getBalance(),
            scoreManager.getScore(),
            fallingObjects,
            defaultFallSpeed
        );
    }

    // Mengembalikan sesi permainan beserta posisi objek jatuh dari snapshot
    public void restoreSessionMemento(GameSessionMemento memento) {
        if (memento == null) {
            return;
        }

        // Mengembalikan waktu, saldo, dan skor tersimpan
        restoreElapsedTime(memento.getElapsedTime());
        restoreBalanceAndScore(memento.getBalance(), memento.getScore());

        // Mengembalikan objek lama ke Object Pool sebelum memulihkan snapshot
        for (int i = fallingObjects.size - 1; i >= 0; i--) {
            objectFactory.freeObject(fallingObjects.removeIndex(i));
        }
        objectsToRecycle.clear();

        // Memulihkan tiap objek jatuh pada koordinat dan tipe terakhirnya
        if (objectFactory != null) {
            for (GameSessionMemento.FallingObjectSnapshot snap : memento.getActiveObjects()) {
                FallingObject obj = objectFactory.obtainObject(
                    snap.type,
                    snap.x,
                    snap.y,
                    snap.size,
                    snap.speed
                );
                fallingObjects.add(obj);
            }
        }
    }

    // Mengambil kondisi permainan
    public GameState getGameState() {
        return currentState.getState();
    }

    // Memeriksa apakah permainan sudah berakhir
    public boolean isGameOver() {
        return getGameState() == GameState.GAME_OVER;
    }

    // Menghentikan sementara permainan.
    public void pause() {

        if (getGameState() == GameState.PLAYING) {
            changeState(new PausedState());
        }
    }

    // Melanjutkan permainan setelah dijeda.
    public void resume() {

        if (getGameState() == GameState.PAUSED) {
            changeState(new PlayingState());
        }
    }

    // Mengatur ulang kondisi permainan
    public void reset() {

        // Mengembalikan seluruh objek aktif ke Object Pool
        for (int i = fallingObjects.size - 1; i >= 0; i--) {

            FallingObject object = fallingObjects.removeIndex(i);

            objectFactory.freeObject(object);
        }

        // Mengosongkan daftar objek daur ulang
        objectsToRecycle.clear();

        // Mengatur ulang waktu permainan
        elapsedTime = 0f;
        spawnTimer = 0f;

        // Mengembalikan saldo dan skor ke nilai awal
        scoreManager.reset();

        // Mengembalikan posisi pemain ke posisi awal
        if (player != null) {
            player.reset();
        }

        // Mengaktifkan kembali permainan
        changeState(new PlayingState());
    }
    // Membersihkan resource yang digunakan selama gameplay.
    public void dispose() {
        collisionManager.dispose();
    }
}
