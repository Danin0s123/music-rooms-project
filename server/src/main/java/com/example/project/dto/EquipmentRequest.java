package com.example.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EquipmentRequest(
        @NotBlank(message = "שם הציוד הוא שדה חובה")
        @Size(max = 100, message = "שם הציוד עד 100 תווים")
        String equipmentName,

        @NotNull(message = "כמות היא שדה חובה")
        @Min(value = 0, message = "כמות לא יכולה להיות שלילית")
        Integer quantity
) {
}
