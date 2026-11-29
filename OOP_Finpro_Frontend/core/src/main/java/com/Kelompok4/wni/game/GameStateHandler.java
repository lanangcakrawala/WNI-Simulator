package com.Kelompok4.wni.game;

// Kontrak perilaku untuk setiap kondisi permainan.
public interface GameStateHandler {

    // Mengambil identitas state.
    GameState getState();

    // Menjalankan update sesuai kondisi permainan.
    void update(
        GameController controller,
        float delta,
        float screenWidth,
        float screenHeight
    );
}
