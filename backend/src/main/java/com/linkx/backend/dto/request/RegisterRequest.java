package com.linkx.backend.dto.request;

public record RegisterRequest(

        String name,
        String username,
        String email,
        String password

) {

    @Override
    public String toString() {

        return "RegisterRequest[REDACTED]";
    }
}