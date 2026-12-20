package com.linkx.backend.dto.request;

import jakarta.validation.constraints.*;
import java.net.URI;
import java.time.Instant;

public record CreateLinkRequest(

        @NotBlank(message = "Original URL is required")
        @Size(max = 2048)
        String originalUrl,

        @Pattern(
                regexp = "[a-zA-Z0-9_-]{3,50}",
                message = "Invalid custom alias"
        )
        String customAlias,

        @Size(max = 255)
        String title,

        @Future(message = "Expiration must be in the future")
        Instant expiresAt

) {

    @AssertTrue(message = "Invalid HTTP or HTTPS URL")
    public boolean isOriginalUrlValid() {

        if (originalUrl == null || originalUrl.isBlank()) {
            return true;
        }

        try {
            URI uri = URI.create(originalUrl);

            String scheme = uri.getScheme();
            int port = uri.getPort();

            boolean validScheme =
                    "http".equalsIgnoreCase(scheme) ||
                            "https".equalsIgnoreCase(scheme);

            boolean validPort =
                    port == -1 || (port >= 1 && port <= 65535);

            return validScheme
                    && uri.getHost() != null
                    && uri.getRawUserInfo() == null
                    && validPort;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}