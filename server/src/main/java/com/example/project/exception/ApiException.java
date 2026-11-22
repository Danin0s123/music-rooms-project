package com.example.project.exception;

import org.springframework.http.HttpStatus;

/** חריגה עסקית עם קוד מצב. הטיפול בה מרוכז ב-GlobalExceptionHandler */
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
