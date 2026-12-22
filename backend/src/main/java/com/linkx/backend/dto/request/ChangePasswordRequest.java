package com.linkx.backend.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

import java.nio.charset.StandardCharsets;

public record ChangePasswordRequest(

        @NotBlank(message = "Current password is required")
        String currentPassword,

        @NotBlank(message = "New password is required")
        String newPassword

) {

    @AssertTrue(message = "Current password must not exceed 72 UTF-8 bytes")
    public boolean isCurrentPasswordLengthValid() {

        if (currentPassword == null) {
            return true;
        }

        return currentPassword
                .getBytes(StandardCharsets.UTF_8).length <= 72;
    }


    @AssertTrue(
            message = "New password must contain at least 15 characters and must not exceed 72 UTF-8 bytes"
    )
    public boolean isNewPasswordLengthValid() {

        if (newPassword == null || newPassword.isBlank()) {
            return true;
        }

        int characterCount = newPassword.codePointCount(
                0,
                newPassword.length()
        );

        int byteCount = newPassword
                .getBytes(StandardCharsets.UTF_8).length;

        return characterCount >= 15 && byteCount <= 72;
    }


    @Override
    public String toString() {

        return "ChangePasswordRequest[REDACTED]";
    }
}