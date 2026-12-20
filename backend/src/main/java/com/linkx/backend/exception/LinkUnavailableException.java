package com.linkx.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.GONE)
public class LinkUnavailableException extends RuntimeException {

    public LinkUnavailableException(String message) {

        super(message);
    }
}