
package com.Kelompok4.wni.commands;

import com.Kelompok4.wni.entities.Player;

// Command untuk menggerakkan Player ke kanan.
public class MoveRightCommand implements GameCommand {

    private final Player player;

    public MoveRightCommand(Player player) {
        this.player = player;
    }

    @Override
    public void execute(float delta) {
        player.moveRight(delta);
    }
}
