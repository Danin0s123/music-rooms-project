package com.example.project.service;

import org.springframework.http.HttpStatus;

// שגיאה עסקית עם קוד מצב (404, 400, 409, 403). מטופלת ב-GlobalExceptionHandler
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
