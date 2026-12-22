package com.linkx.backend.exception;

import com.linkx.backend.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Instant;
import java.util.ArrayList;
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
                request,
                List.of()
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
                request,
                List.of()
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
                request,
                List.of()
        );
    }


    // Handle Request DTO Validation Errors

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException e,
            HttpServletRequest request) {

        List<String> errors = new ArrayList<>();

        for (ObjectError error :
                e.getBindingResult().getAllErrors()) {

            errors.add(error.getDefaultMessage());
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request,
                errors
        );
    }


    // Handle Controller Method Parameter Validation

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            HandlerMethodValidationException e,
            HttpServletRequest request) {

        // Return value validation is a server-side error

        if (e.isForReturnValue()) {

            return buildErrorResponse(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred",
                    request,
                    List.of()
            );
        }

        List<String> errors = new ArrayList<>();

        for (MessageSourceResolvable error : e.getAllErrors()) {

            errors.add(error.getDefaultMessage());
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request,
                errors
        );
    }


    // Handle Missing Request Parameter

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(
            MissingServletRequestParameterException e,
            HttpServletRequest request) {

        String message =
                "Required parameter is missing: "
                        + e.getParameterName();

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                message,
                request,
                List.of()
        );
    }


    // Handle Invalid JSON or Incorrect Data Format

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException e,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request body or data format",
                request,
                List.of()
        );
    }


    // Handle Duplicate User Account

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateAccount(
            AccountAlreadyExistsException e,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.CONFLICT,
                e.getMessage(),
                request,
                List.of()
        );
    }


    // Handle Invalid Password

    @ExceptionHandler(InvalidPasswordException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPassword(
            InvalidPasswordException exception,
            HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request,
                List.of()
        );
    }


    // Common Error Response Builder

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            List<String> errors) {

        ErrorResponse response = new ErrorResponse(
                Instant.now(),
                status.value(),
                message,
                request.getRequestURI(),
                errors
        );

        return ResponseEntity
                .status(status)
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}