package com.linkx.backend.dto.response;

import java.time.Instant;

public record LinkResponse(

        Long id,
        String originalUrl,
        String shortCode,
        String shortUrl,
        String title,
        boolean active,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt,
        long totalClicks

) {
}
