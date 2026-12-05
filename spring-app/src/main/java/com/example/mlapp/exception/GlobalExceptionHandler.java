package com.example.mlapp.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentNotValidException.class
    })
    public ResponseEntity<ErrorBody> handleBadRequest(
            Exception ex) {
        ErrorBody error = new ErrorBody(
                "INVALID_ARGUMENT",
                "Request content does not meet API requirements"
        );
        return ResponseEntity
                .badRequest()
                .body(error);
    }
}
