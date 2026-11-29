package com.kelompok4.oop_finpro_backend.controller;

import com.kelompok4.oop_finpro_backend.model.Score;
import com.kelompok4.oop_finpro_backend.service.ScoreService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
@CrossOrigin(origins = "*")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @PostMapping
    public Score saveHighScore(@RequestBody Score score) {
        return scoreService.saveHighScore(score);
    }

    @GetMapping
    public List<Score> getLeaderboard() {
        return scoreService.getLeaderboard();
    }

    @GetMapping("/{username}")
    public Score getPlayerHighScore(@PathVariable String username) {
        return scoreService.getPlayerHighScore(username);
    }
}
