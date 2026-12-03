package com.kelompok4.oop_finpro_backend.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("message", "WNI Simulator Backend is running");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @GetMapping("/info")
    public Map<String, Object> appInfo() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("App Name", "OOP_Finpro_Backend");
        info.put("Version", "0.0.1-SNAPSHOT");
        info.put("Description", "Backend for WNI Simulator (Kelompok 4)");

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("saveScore", "POST /api/scores");
        endpoints.put("leaderboard", "GET /api/scores");
        endpoints.put("playerScore", "GET /api/scores/{username}");
        endpoints.put("health", "GET /api/health");
        endpoints.put("info", "GET /api/info");

        info.put("endpoints", endpoints);
        return info;
    }
}
