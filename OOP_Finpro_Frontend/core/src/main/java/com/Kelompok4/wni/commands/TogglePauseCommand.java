
package com.Kelompok4.wni.commands;

import com.Kelompok4.wni.game.GameController;
import com.Kelompok4.wni.game.GameState;

// Command untuk mengubah kondisi Pause dan Resume.
public class TogglePauseCommand implements GameCommand {

    private final GameController controller;

    public TogglePauseCommand(GameController controller) {
        this.controller = controller;
    }

    @Override
    public void execute(float delta) {

        if (controller.getGameState() == GameState.PLAYING) {

            controller.pause();

        } else if (controller.getGameState() == GameState.PAUSED) {

            controller.resume();
        }
    }
}
