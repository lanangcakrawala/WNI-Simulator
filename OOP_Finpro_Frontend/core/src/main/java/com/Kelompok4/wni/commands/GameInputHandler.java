
package com.Kelompok4.wni.commands;

import com.Kelompok4.wni.entities.Player;
import com.Kelompok4.wni.game.GameController;
import com.Kelompok4.wni.game.GameState;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

// Menghubungkan input keyboard dengan Command Pattern.
public class GameInputHandler {

    private final GameController controller;

    private final GameCommand moveLeftCommand;
    private final GameCommand moveRightCommand;
    private final GameCommand togglePauseCommand;
    private final GameCommand restartCommand;

    public GameInputHandler(
        GameController controller,
        Player player
    ) {

        this.controller = controller;

        moveLeftCommand = new MoveLeftCommand(player);
        moveRightCommand = new MoveRightCommand(player);
        togglePauseCommand = new TogglePauseCommand(controller);
        restartCommand = new RestartCommand(controller);
    }

    // Membaca input keyboard dan menjalankan command.
    public void handleInput(float delta) {

        delta = Math.min(Math.max(delta, 0f), 0.05f);

        // Pause dan Resume.
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            togglePauseCommand.execute(delta);
        }

        // Restart ketika Game Over.
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            restartCommand.execute(delta);
        }

        // Pergerakan hanya saat permainan berjalan.
        if (controller.getGameState() != GameState.PLAYING) {
            return;
        }

        // Gerakan ke kiri.
        if (
            Gdx.input.isKeyPressed(Input.Keys.A) ||
                Gdx.input.isKeyPressed(Input.Keys.LEFT)
        ) {
            moveLeftCommand.execute(delta);
        }

        // Gerakan ke kanan.
        if (
            Gdx.input.isKeyPressed(Input.Keys.D) ||
                Gdx.input.isKeyPressed(Input.Keys.RIGHT)
        ) {
            moveRightCommand.execute(delta);
        }
    }
}
