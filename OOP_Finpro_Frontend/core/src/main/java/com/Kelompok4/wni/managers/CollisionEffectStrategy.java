package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;

public interface CollisionEffectStrategy {
    void onObjectCaught(FallingObject object, ScoreManager scoreManager);
}
