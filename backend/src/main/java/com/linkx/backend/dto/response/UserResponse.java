package com.linkx.backend.dto.response;

import java.time.Instant;

public record UserResponse(

        Long id,
        String name,
        String username,
        String email,
        boolean active,
        Instant createdAt,
        Instant updatedAt

) {
}