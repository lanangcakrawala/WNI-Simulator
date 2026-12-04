
package com.kelompok4.oop_finpro_backend.service;

import com.kelompok4.oop_finpro_backend.model.Score;
import com.kelompok4.oop_finpro_backend.repository.ScoreRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class ScoreService {

    private final ScoreRepository scoreRepository;

    public ScoreService(ScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    // Menyimpan progress dan memperbarui high score pemain.
    public Score saveHighScore(Score request) {

        // Validasi username.
        if (request == null ||
                request.getUsername() == null ||
                request.getUsername().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username tidak boleh kosong.");
        }

        String username = request.getUsername().trim();

        if (username.length() > 20) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username maksimal 20 karakter.");
        }

        if (request.getHighestScore() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Score tidak boleh negatif.");
        }

        // Mencari data pemain berdasarkan username.
        Optional<Score> existingOpt = scoreRepository.findByUsernameIgnoreCase(username);

        // Jika pemain belum memiliki data, buat data baru.
        if (existingOpt.isEmpty()) {

            Score newScore = new Score(
                    username,
                    request.getHighestScore(),
                    request.getBalance(),
                    Math.max(0f, request.getElapsedTime()));

            return scoreRepository.save(newScore);
        }

        // Jika pemain sudah ada, bandingkan dengan prioritas: score -> balance ->
        // elapsedTime.
        Score existing = existingOpt.get();
        int candidateScore = request.getHighestScore();
        int candidateBalance = request.getBalance();
        float candidateElapsedTime = Math.max(0f, request.getElapsedTime());

        if (isBetterRecord(existing, candidateScore, candidateBalance, candidateElapsedTime)) {
            existing.setHighestScore(candidateScore);
            existing.setBalance(candidateBalance);
            existing.setElapsedTime(candidateElapsedTime);
            return scoreRepository.save(existing);
        }

        return existing;
    }

    private boolean isBetterRecord(
            Score existing,
            int candidateScore,
            int candidateBalance,
            float candidateElapsedTime) {
        if (candidateScore != existing.getHighestScore()) {
            return candidateScore > existing.getHighestScore();
        }
        if (candidateBalance != existing.getBalance()) {
            return candidateBalance > existing.getBalance();
        }
        return candidateElapsedTime > existing.getElapsedTime();
    }

    // Mengambil 10 pemain teratas berdasarkan prioritas score, highest balance,
    // lalu waktu bertahan.
    public List<Score> getLeaderboard() {
        return scoreRepository.findTop10ByOrderByHighestScoreDescBalanceDescElapsedTimeDesc();
    }

    // Mengambil data pemain berdasarkan username.
    public Score getPlayerHighScore(String username) {

        if (username == null || username.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Username tidak boleh kosong.");
        }

        return scoreRepository.findByUsernameIgnoreCase(username.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Score untuk '" + username + "' tidak ditemukan."));
    }
}
