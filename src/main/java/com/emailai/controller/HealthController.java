package com.emailai.controller;

import com.emailai.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("service", "Email AI Backend");
        health.put("version", "1.0.0");
        return ApiResponse.success(health);
    }

    @GetMapping("/info")
    public ApiResponse<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "Email AI Backend");
        info.put("description", "AI-powered email management system");
        info.put("version", "1.0.0");
        info.put("features", new String[]{
                "Multi-account email sync",
                "AI email analysis",
                "Smart categorization",
                "Priority assessment",
                "Task extraction",
                "Sentiment analysis",
                "Reply suggestions"
        });
        return ApiResponse.success(info);
    }
}
