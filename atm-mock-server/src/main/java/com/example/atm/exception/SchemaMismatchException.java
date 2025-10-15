package com.example.atm.exception;

import org.springframework.http.HttpStatus;

public class SchemaMismatchException extends ApiException {
    public SchemaMismatchException(String message, String hint) {
        super(HttpStatus.PRECONDITION_FAILED, "SCHEMA.MISMATCH", message, hint);
    }
}
