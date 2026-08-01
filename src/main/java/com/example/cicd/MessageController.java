package com.example.cicd;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageController {

    private final String applicationVersion;

    public MessageController(
            @Value("${application.version:development}") String applicationVersion) {
        this.applicationVersion = applicationVersion;
    }

    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> response = new LinkedHashMap<>();

        response.put("application", "Java CI/CD Application");
        response.put("version", applicationVersion);
        response.put("status", "running");
        response.put("timestamp", Instant.now().toString());

        return response;
    }

    @GetMapping("/api/message")
    public Map<String, String> message() {
        return Map.of(
            "message", "Application deployed through Jenkins and GitOps",
            "version", applicationVersion
        );
    }
}
