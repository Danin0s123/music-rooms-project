package com.example.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EquipmentRequest(
        @NotBlank(message = "יש למלא שם ציוד") String equipmentName,
        @NotNull @Min(value = 0, message = "כמות לא יכולה להיות שלילית") Integer quantity) {
}
