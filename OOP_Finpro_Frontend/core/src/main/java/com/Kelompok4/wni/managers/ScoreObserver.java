package com.Kelompok4.wni.managers;

// Mengamati perubahan saldo, skor, dan status game over pada ScoreManager
public interface ScoreObserver {
    void onScoreUpdated(int newBalance, int newScore, boolean isGameOver);
}
