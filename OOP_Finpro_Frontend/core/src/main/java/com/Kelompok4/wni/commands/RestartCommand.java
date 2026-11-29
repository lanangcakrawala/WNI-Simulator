package com.Kelompok4.wni.commands;

import com.Kelompok4.wni.game.GameController;
import com.Kelompok4.wni.game.GameState;

// Command untuk memulai ulang permainan.
public class RestartCommand implements GameCommand {

    private final GameController controller;

    public RestartCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public void execute(float delta) {

        // Restart hanya bisa dilakukan ketika Game Over.
        if (controller.getGameState() == GameState.GAME_OVER) {
            controller.reset();
        }
    }
}
