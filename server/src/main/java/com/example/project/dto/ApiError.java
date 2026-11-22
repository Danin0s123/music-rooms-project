package com.example.project.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** מבנה אחיד לכל הודעות השגיאה שהשרת מחזיר */
public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path,
                       Map<String, String> fieldErrors) {
}
