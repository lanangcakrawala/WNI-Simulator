package com.Kelompok4.wni.game;

// State ketika permainan sudah berakhir.
public class GameOverState implements GameStateHandler {

    @Override
    public GameState getState() {
        return GameState.GAME_OVER;
    }

    @Override
    public void update(
        GameController controller,
        float delta,
        float screenWidth,
        float screenHeight
    ) {

        // Gameplay tidak diperbarui setelah Game Over.
    }
}
