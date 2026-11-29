
package com.Kelompok4.wni.game;

// State ketika permainan sedang berjalan.
public class PlayingState implements GameStateHandler {

    @Override
    public GameState getState() {
        return GameState.PLAYING;
    }

    @Override
    public void update(
        GameController controller,
        float delta,
        float screenWidth,
        float screenHeight
    ) {

        // Menjalankan logika utama gameplay.
        controller.updatePlaying(
            delta,
            screenWidth,
            screenHeight
        );
    }
}
