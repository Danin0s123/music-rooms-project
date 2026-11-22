package com.example.project.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull(message = "יש לבחור חדר")
        Integer roomId,

        @NotNull(message = "שעת התחלה היא שדה חובה")
        @Future(message = "אפשר להזמין רק לזמן עתידי")
        LocalDateTime startTime,

        @NotNull(message = "שעת סיום היא שדה חובה")
        LocalDateTime endTime
) {
}
