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

    public Score saveHighScore(Score request) {
        if (request == null || request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username tidak boleh kosong.");
        }

        String username = request.getUsername().trim();
        if (username.length() > 20) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username maksimal 20 karakter.");
        }

        if (request.getHighestScore() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Score tidak boleh negatif.");
        }

        Optional<Score> existingOpt = scoreRepository.findByUsernameIgnoreCase(username);
        if (existingOpt.isEmpty()) {
            Score newScore = new Score(
                username,
                request.getHighestScore(),
                request.getBalance(),
                Math.max(0f, request.getElapsedTime())
            );
            return scoreRepository.save(newScore);
        }

        Score existing = existingOpt.get();
        if (request.getHighestScore() > existing.getHighestScore()) {
            existing.setHighestScore(request.getHighestScore());
            existing.setBalance(request.getBalance());
            existing.setElapsedTime(Math.max(0f, request.getElapsedTime()));
            return scoreRepository.save(existing);
        }

        return existing;
    }

    public List<Score> getLeaderboard() {
        return scoreRepository.findTop10ByOrderByHighestScoreDesc();
    }

    public Score getPlayerHighScore(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username tidak boleh kosong.");
        }

        return scoreRepository.findByUsernameIgnoreCase(username.trim())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Score untuk '" + username + "' tidak ditemukan."
            ));
    }
}
