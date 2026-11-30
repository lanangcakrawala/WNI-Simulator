package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;

public class DefaultCollisionEffectStrategy implements CollisionEffectStrategy {

    @Override
    public void onObjectCaught(FallingObject object, ScoreManager scoreManager) {
        if (object == null || scoreManager == null || object.getType() == null) {
            return;
        }
        scoreManager.applyObject(object.getType());
    }
}
