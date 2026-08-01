package com.example.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;

class MessageControllerTest {

    private final MessageController controller =
        new MessageController("test-version");

    @Test
    void homeShouldReturnApplicationStatus() {
        Map<String, Object> response = controller.home();

        assertEquals(
            "Java CI/CD Application",
            response.get("application")
        );

        assertEquals("test-version", response.get("version"));
        assertEquals("running", response.get("status"));
        assertNotNull(response.get("timestamp"));
    }

    @Test
    void messageShouldReturnDeploymentMessage() {
        Map<String, String> response = controller.message();

        assertEquals(
            "Application deployed through Jenkins and GitOps",
            response.get("message")
        );

        assertEquals("test-version", response.get("version"));
    }
}
