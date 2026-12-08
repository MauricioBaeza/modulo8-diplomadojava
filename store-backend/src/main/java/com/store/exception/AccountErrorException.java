package com.store.exception;

public class AccountErrorException extends RuntimeException {
    public AccountErrorException(String message) {
        super(message);
    }
}
