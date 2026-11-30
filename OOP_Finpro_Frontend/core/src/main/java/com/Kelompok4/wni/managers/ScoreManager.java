package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;
import com.badlogic.gdx.utils.Array;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScoreManager {

    public static final int DEFAULT_INITIAL_BALANCE = 500000;

    private int balance;
    private int score;
    private final List<ScoreObserver> observers = new ArrayList<>();

    public ScoreManager() {
        reset();
    }

    public void addObserver(ScoreObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(ScoreObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        boolean gameOver = isGameOver();
        for (ScoreObserver observer : observers) {
            observer.onScoreUpdated(balance, score, gameOver);
        }
    }

    public void applyObject(FallingObject.Type type) {
        if (type == null) {
            return;
        }

        balance += type.getBalanceChange();
        score = Math.max(0, score + 1);
        notifyObservers();
    }

    public int getBalance() {
        return balance;
    }

    public int getScore() {
        return score;
    }

    public void restoreProgress(int savedBalance, int savedScore) {
        // menyimpan progress yang sudah dilakukan si user
        balance = Math.max(0, savedBalance);
        score = Math.max(0, savedScore);
        notifyObservers();
    }

    public GameSessionMemento createMemento(float elapsedTime, Array<FallingObject> activeObjects, float currentFallSpeed) {
        return new GameSessionMemento(elapsedTime, balance, score, activeObjects, currentFallSpeed);
    }

    public void restoreFromMemento(GameSessionMemento memento) {
        if (memento == null) {
            return;
        }
        restoreProgress(memento.getBalance(), memento.getScore());
    }

    public boolean isGameOver() {
        return balance <= 0;
    }

    public String getFormattedBalance() {
        NumberFormat format = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + format.format(balance);
    }

    public void reset() {
        balance = DEFAULT_INITIAL_BALANCE;
        score = 0;
        notifyObservers();
    }
}
