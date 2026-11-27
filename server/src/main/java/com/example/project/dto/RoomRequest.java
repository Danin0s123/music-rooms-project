package com.example.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoomRequest(
        @NotBlank(message = "יש למלא שם חדר") String roomName,
        @NotNull @Min(value = 1, message = "קיבולת של 1 לפחות") Integer capacity,
        String acoustics,
        Boolean active) {
}
