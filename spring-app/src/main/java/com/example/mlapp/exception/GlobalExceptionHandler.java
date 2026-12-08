package com.example.mlapp.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ServerWebInputException.class, WebExchangeBindException.class})
    public ResponseEntity<ErrorBody> handleBadRequest(Exception ex) {
        ErrorBody error = new ErrorBody(
                "INVALID_ARGUMENT",
                "Request content does not meet API requirements"
        );
        return ResponseEntity
                .badRequest()
                .body(error);
    }
}
