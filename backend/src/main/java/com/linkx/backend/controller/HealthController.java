package com.linkx.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")
    public Map<String, String> health() {

        return Map.of(
                "application", "LinkX",
                "status", "UP",
                "message", "LinkX backend is running successfully"
        );
    }

    @GetMapping("/health/database")
    public ResponseEntity<Map<String, String>> databaseHealth() {

        try {

            Integer result = jdbcTemplate.queryForObject(
                    "SELECT 1", Integer.class
            );

            if (Integer.valueOf(1).equals(result)) {

                return ResponseEntity.ok(
                        Map.of(
                                "database", "MySQL",
                                "status", "UP"
                        )
                );
            }

        } catch (DataAccessException exception) {

            // Do not expose internal database error details.
        }

        return ResponseEntity.status(503)
                .body(
                        Map.of(
                                "database", "MySQL",
                                "status", "DOWN"
                        )
                );
    }
}