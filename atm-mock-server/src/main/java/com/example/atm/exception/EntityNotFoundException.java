package com.example.atm.exception;

import org.springframework.http.HttpStatus;

public class EntityNotFoundException extends ApiException {
    public EntityNotFoundException(String code, String message, String hint) {
        super(HttpStatus.NOT_FOUND, code, message, hint);
    }
}
