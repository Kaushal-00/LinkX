package com.linkx.backend.dto.request;

import com.linkx.backend.util.UrlValidator;

import jakarta.validation.constraints.*;

import java.time.Instant;

public record UpdateLinkRequest(

        @NotBlank(message = "Original URL is required")
        @Size(max = 2048)
        String originalUrl,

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

        return UrlValidator.isValid(originalUrl);
    }
}