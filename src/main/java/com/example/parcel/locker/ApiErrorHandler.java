package com.example.parcel.locker;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice   // handles errors from all controllers
public class ApiErrorHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)   // 409
    public Map<String, String> handleDuplicate(DataIntegrityViolationException e) {
        return Map.of("error", "email or phone already registered");
    }
}