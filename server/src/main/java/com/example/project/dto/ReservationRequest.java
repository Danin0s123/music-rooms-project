package com.example.project.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull(message = "יש לבחור חדר") Integer roomId,
        @NotNull(message = "יש לבחור שעת התחלה") LocalDateTime startTime,
        @NotNull(message = "יש לבחור שעת סיום") LocalDateTime endTime) {
}
