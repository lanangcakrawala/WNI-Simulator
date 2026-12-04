package com.Kelompok4.wni.managers;

import com.Kelompok4.wni.entities.FallingObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Mengelola saldo, skor, dan notifikasi perubahan ke observer
public class ScoreManager {

    // Saldo awal pemain
    public static final int DEFAULT_INITIAL_BALANCE = 500000;

    private int balance;
    private int highestBalance;
    private int score;
    private final List<ScoreObserver> observers = new ArrayList<>();

    // Menginisialisasi saldo dan skor ke kondisi awal
    public ScoreManager() {
        reset();
    }

    // Mendaftarkan observer baru jika belum terdaftar
    public void addObserver(ScoreObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Menghapus observer dari daftar notifikasi
    public void removeObserver(ScoreObserver observer) {
        observers.remove(observer);
    }

    // Memberi tahu seluruh observer ketika saldo, skor, atau status game over berubah
    private void notifyObservers() {
        boolean gameOver = isGameOver();
        for (ScoreObserver observer : observers) {
            observer.onScoreUpdated(balance, score, gameOver);
        }
    }

    // Menerapkan efek objek jatuh ke saldo dan skor lalu menyiarkan pembaruan
    public void applyObject(FallingObject.Type type) {
        if (type == null) {
            return;
        }

        balance += type.getBalanceChange();
        if (balance > highestBalance) {
            highestBalance = balance;
        }
        if (type.getBalanceChange() > 0) {
            score = Math.max(0, score + 1);
        }
        notifyObservers();
    }

    // Mengambil saldo saat ini
    public int getBalance() {
        return balance;
    }

    // Mengambil saldo tertinggi yang pernah dicapai selama sesi bermain
    public int getHighestBalance() {
        return highestBalance;
    }

    // Mengambil skor saat ini
    public int getScore() {
        return score;
    }

    // Memulihkan saldo dan skor tersimpan lalu menyiarkan pembaruan
    public void restoreProgress(int savedBalance, int savedScore) {
        restoreProgress(savedBalance, Math.max(DEFAULT_INITIAL_BALANCE, savedBalance), savedScore);
    }

    // Memulihkan saldo, saldo tertinggi, dan skor tersimpan lalu menyiarkan pembaruan
    public void restoreProgress(int savedBalance, int savedHighestBalance, int savedScore) {
        balance = Math.max(0, savedBalance);
        highestBalance = Math.max(balance, savedHighestBalance);
        score = Math.max(0, savedScore);
        notifyObservers();
    }

    // Memeriksa apakah saldo sudah habis
    public boolean isGameOver() {
        return balance <= 0;
    }

    // Memformat saldo ke mata uang Rupiah
    public String getFormattedBalance() {
        NumberFormat format = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + format.format(balance);
    }

    // Mengatur ulang saldo dan skor ke nilai awal
    public void reset() {
        balance = DEFAULT_INITIAL_BALANCE;
        highestBalance = DEFAULT_INITIAL_BALANCE;
        score = 0;
        notifyObservers();
    }
}
