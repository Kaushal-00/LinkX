package com.linkx.backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdateProfileRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Username is required")
        @Pattern(
                regexp = "[a-zA-Z0-9_]{3,30}",
                message = "Username must contain 3 to 30 letters, numbers or underscores"
        )
        String username

) {
}