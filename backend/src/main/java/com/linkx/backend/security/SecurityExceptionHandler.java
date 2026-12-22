package com.linkx.backend.security;

import com.linkx.backend.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.session.SessionInformationExpiredEvent;

import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Component
public class SecurityExceptionHandler implements
        AuthenticationEntryPoint,
        AuthenticationFailureHandler,
        AccessDeniedHandler {

    private final JsonMapper jsonMapper;


    // Constructor Injection

    @Autowired
    public SecurityExceptionHandler(JsonMapper jsonMapper) {

        this.jsonMapper = jsonMapper;
    }


    // Handle Unauthenticated Requests

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        writeErrorResponse(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Authentication required"
        );
    }


    // Handle Login Failures

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        if (exception instanceof AuthenticationServiceException) {

            writeErrorResponse(
                    request,
                    response,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to complete authentication"
            );

            return;
        }

        writeErrorResponse(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }


    // Handle Access Denied and CSRF Failures

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException {

        if (exception instanceof CsrfException) {

            writeErrorResponse(
                    request,
                    response,
                    HttpStatus.FORBIDDEN,
                    "Invalid or missing CSRF token"
            );

            return;
        }

        writeErrorResponse(
                request,
                response,
                HttpStatus.FORBIDDEN,
                "Access denied"
        );
    }


    // Handle Expired Authenticated Sessions

    public void handleExpiredSession(
            SessionInformationExpiredEvent event)
            throws IOException {

        writeErrorResponse(
                event.getRequest(),
                event.getResponse(),
                HttpStatus.UNAUTHORIZED,
                "Session expired. Please log in again"
        );
    }


    // Common Method for Writing JSON Error Responses

    private void writeErrorResponse(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String message)
            throws IOException {

        ErrorResponse errorResponse = new ErrorResponse(
                Instant.now(),
                status.value(),
                message,
                request.getRequestURI(),
                List.of()
        );

        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        jsonMapper.writeValue(
                response.getOutputStream(),
                errorResponse
        );
    }
}