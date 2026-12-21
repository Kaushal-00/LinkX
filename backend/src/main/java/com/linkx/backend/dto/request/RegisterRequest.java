package com.linkx.backend.dto.request;

import jakarta.validation.constraints.*;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100,
                message = "Name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Username is required")
        @Pattern(
                regexp = "[a-zA-Z0-9_]{3,30}",
                message = "Username must contain 3 to 30 letters, numbers or underscores"
        )
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 254,
                message = "Email must not exceed 254 characters")
        String email,

        @NotBlank(message = "Password is required")
        String password

) {

    // Validate Password Length

    @AssertTrue(
            message = "Password must contain at least 15 characters and must not exceed 72 UTF-8 bytes"
    )
    public boolean isPasswordLengthValid() {

        if (password == null || password.isBlank()) {
            return true;
        }

        int characterCount =
                password.codePointCount(0, password.length());

        int byteCount =
                password.getBytes(StandardCharsets.UTF_8).length;

        return characterCount >= 15 && byteCount <= 72;
    }


    // Prevent Password Exposure in Logs

    @Override
    public String toString() {

        return "RegisterRequest[REDACTED]";
    }
}