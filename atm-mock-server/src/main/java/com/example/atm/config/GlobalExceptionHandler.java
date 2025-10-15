package com.example.atm.config;

import com.example.atm.exception.ApiException;
import com.example.atm.model.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, HttpServletRequest request) {
        return buildResponse(ex.getStatus(), ex.getCode(), ex.getMessage(), ex.getHint(), request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "BAD_REQUEST.INVALID", "Некорректное тело запроса", ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL.ERROR", "Необработанная ошибка", ex.getMessage(), request);
    }

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String code, String message, String hint, HttpServletRequest request) {
        String traceId = Optional.ofNullable((String) request.getAttribute(HeadersFilter.REQUEST_ID_ATTR))
            .orElseGet(() -> Optional.ofNullable(request.getHeader("X-Request-Id")).orElse(UUID.randomUUID().toString()));
        ErrorResponse error = new ErrorResponse()
            .traceId(traceId)
            .code(code)
            .message(message);
        if (hint != null && !hint.isBlank()) {
            error.setHint(hint);
        }
        return ResponseEntity.status(status).body(error);
    }
}
