
package com.Kelompok4.wni.commands;

import com.Kelompok4.wni.entities.Player;

// Command untuk menggerakkan Player ke kiri.
public class MoveLeftCommand implements GameCommand {

    private final Player player;

    public MoveLeftCommand(Player player) {
        this.player = player;
    }

    @Override
    public void execute(float delta) {
        player.moveLeft(delta);
    }
}
