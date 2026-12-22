package com.linkx.backend.controller;

import com.linkx.backend.dto.request.RegisterRequest;
import com.linkx.backend.dto.request.UpdateProfileRequest;
import com.linkx.backend.dto.request.ChangePasswordRequest;
import com.linkx.backend.dto.response.UserResponse;
import com.linkx.backend.service.IAuthService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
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


    // Update User Profile

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {

        UserResponse response =
                authService.updateProfile(request);

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Check Username Availability

    @GetMapping("/username-availability")
    public ResponseEntity<Map<String, Object>> checkUsernameAvailability(

            @RequestParam
            @Pattern(
                    regexp = "[a-zA-Z0-9_]{3,30}",
                    message = "Invalid username"
            )
            String username) {

        boolean available =
                authService.isUsernameAvailable(username);

        Map<String, Object> response = Map.of(
                "username", username,
                "available", available
        );

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Change Password

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse,
            Authentication authentication) {

        authService.changePassword(request);


        // Immediately Invalidate Current Session

        SecurityContextLogoutHandler logoutHandler =
                new SecurityContextLogoutHandler();

        logoutHandler.logout(
                httpRequest,
                httpResponse,
                authentication
        );


        // Clear Session Cookie

        CookieClearingLogoutHandler cookieHandler =
                new CookieClearingLogoutHandler("JSESSIONID");

        cookieHandler.logout(
                httpRequest,
                httpResponse,
                authentication
        );

        return ResponseEntity
                .noContent()
                .cacheControl(CacheControl.noStore())
                .build();
    }
}