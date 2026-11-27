package com.example.project.dto;

// מבנה אחיד לכל הודעות השגיאה
public record ErrorResponse(int status, String message) {
}
