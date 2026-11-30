package com.Kelompok4.wni.managers;

public interface ScoreObserver {
    void onScoreUpdated(int newBalance, int newScore, boolean isGameOver);
}
