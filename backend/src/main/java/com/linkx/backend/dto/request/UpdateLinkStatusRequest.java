package com.linkx.backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateLinkStatusRequest(

        @NotNull(message = "Active status is required")
        Boolean active

) {
}