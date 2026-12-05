package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;
import com.Kelompok4.wni.entities.Player;
import com.badlogic.gdx.utils.Array;

import com.badlogic.gdx.utils.Disposable;

public class CollisionManager implements Disposable {

    private CollisionEffectStrategy effectStrategy;

    public CollisionManager() {
        this(new DefaultCollisionEffectStrategy());
    }

    public CollisionManager(CollisionEffectStrategy effectStrategy) {
        this.effectStrategy = effectStrategy != null
            ? effectStrategy
            : new DefaultCollisionEffectStrategy();
    }

    public void setEffectStrategy(CollisionEffectStrategy effectStrategy) {
        if (effectStrategy != null) {
            this.effectStrategy = effectStrategy;
        }
    }

    public void checkCollisions(
        Player player,
        Array<FallingObject> objects,
        ScoreManager scoreManager,
        Array<FallingObject> objectsToRecycle
    ) {
        if (objects == null) {
            return;
        }

        for (int i = objects.size - 1; i >= 0; i--) {
            FallingObject object = objects.get(i);
            if (object == null) {
                objects.removeIndex(i);
                continue;
            }

            boolean caught = isColliding(player, object);
            boolean outOfScreen = !caught && object.isOutOfScreen();

            if (caught || outOfScreen) {
                if (caught) {
                    effectStrategy.onObjectCaught(object, scoreManager);
                }
                recycleObject(object, objects, objectsToRecycle, i);
            }
        }
    }

    @Override
    public void dispose() {
        if (effectStrategy instanceof Disposable) {
            ((Disposable) effectStrategy).dispose();
        }
    }

    private void recycleObject(
        FallingObject object,
        Array<FallingObject> objects,
        Array<FallingObject> objectsToRecycle,
        int index
    ) {
        if (objectsToRecycle != null) {
            objectsToRecycle.add(object);
        }
        objects.removeIndex(index);
    }

    public boolean isColliding(Player player, FallingObject object) {
        if (player == null || object == null) {
            return false;
        }
        if (player.getBounds() == null || object.getBounds() == null) {
            return false;
        }
        return player.getBounds().overlaps(object.getBounds());
    }
}
