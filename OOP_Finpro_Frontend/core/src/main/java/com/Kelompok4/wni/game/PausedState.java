package com.Kelompok4.wni.game;

// State ketika permainan sedang dijeda.
public class PausedState implements GameStateHandler {

    @Override
    public GameState getState() {
        return GameState.PAUSED;
    }

    @Override
    public void update(
        GameController controller,
        float delta,
        float screenWidth,
        float screenHeight
    ) {

        // Tidak menjalankan gameplay selama pause.
    }
}
