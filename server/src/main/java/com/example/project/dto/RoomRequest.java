package com.example.project.dto;

import jakarta.validation.constraints.*;

public record RoomRequest(
        @NotBlank(message = "שם החדר הוא שדה חובה")
        @Size(max = 100, message = "שם החדר עד 100 תווים")
        String roomName,

        @NotNull(message = "קיבולת היא שדה חובה")
        @Min(value = 1, message = "קיבולת מינימלית היא 1")
        @Max(value = 200, message = "קיבולת מקסימלית היא 200")
        Integer capacity,

        @Size(max = 100, message = "אקוסטיקה עד 100 תווים")
        String acoustics,

        Boolean active
) {
}
