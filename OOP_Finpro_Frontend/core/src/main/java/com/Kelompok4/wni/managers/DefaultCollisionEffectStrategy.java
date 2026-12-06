
package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

public class DefaultCollisionEffectStrategy implements CollisionEffectStrategy, Disposable {

    private Sound judolSFX;

    public DefaultCollisionEffectStrategy() {
        judolSFX = Gdx.audio.newSound(
            Gdx.files.internal("audio/SFX_Judol.mp3")
        );
    }

    @Override
    public void onObjectCaught(FallingObject object, ScoreManager scoreManager) {
        if (object == null || scoreManager == null || object.getType() == null) {
            return;
        }

        // Memproses skor objek yang tertangkap.
        scoreManager.applyObject(object.getType());

        // Memainkan SFX hanya ketika objek JUDOL/Tax tertangkap.
        if (object.getType() == FallingObject.Type.JUDOL ||
            object.getType() == FallingObject.Type.TAX) {
            judolSFX.play(1.0f);
        }
    }

    @Override
    public void dispose() {
        if (judolSFX != null) {
            judolSFX.dispose();
            judolSFX = null;
        }
    }
}
