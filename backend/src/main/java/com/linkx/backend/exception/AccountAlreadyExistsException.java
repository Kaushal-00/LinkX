package com.linkx.backend.exception;

public class AccountAlreadyExistsException
        extends RuntimeException {

    public AccountAlreadyExistsException() {

        super("Username or email is already in use");
    }
}