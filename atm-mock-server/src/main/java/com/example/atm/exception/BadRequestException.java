package com.example.atm.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends ApiException {
    public BadRequestException(String code, String message, String hint) {
        super(HttpStatus.BAD_REQUEST, code, message, hint);
    }
}
