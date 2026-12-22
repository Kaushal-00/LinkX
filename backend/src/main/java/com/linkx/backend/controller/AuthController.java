package com.linkx.backend.controller;

import com.linkx.backend.dto.request.RegisterRequest;
import com.linkx.backend.dto.response.UserResponse;
import com.linkx.backend.service.IAuthService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final IAuthService authService;


    // Constructor Injection

    @Autowired
    public AuthController(IAuthService authService) {

        this.authService = authService;
    }


    // User Registration

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Retrieve CSRF Token

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> getCsrfToken(
            CsrfToken csrfToken) {

        Map<String, String> response = Map.of(
                "headerName", csrfToken.getHeaderName(),
                "token", csrfToken.getToken()
        );

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Get Currently Authenticated User

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {

        UserResponse response =
                authService.getCurrentUser();

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}