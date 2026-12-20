package com.linkx.backend.exception;

import com.linkx.backend.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {


    // Handle Link Not Found

    @ExceptionHandler(LinkNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleLinkNotFound(
            LinkNotFoundException e,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.NOT_FOUND,
                e.getMessage(),
                request
        );
    }


    // Handle Inactive or Expired Link

    @ExceptionHandler(LinkUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleLinkUnavailable(
            LinkUnavailableException e,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.GONE,
                e.getMessage(),
                request
        );
    }


    // Handle Duplicate Alias

    @ExceptionHandler(AliasAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateAlias(
            AliasAlreadyExistsException e,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                e.getMessage(),
                request
        );
    }


    // Common Error Response Builder

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                Instant.now(),
                status.value(),
                message,
                request.getRequestURI(),
                List.of()
        );

        return ResponseEntity
                .status(status)
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}