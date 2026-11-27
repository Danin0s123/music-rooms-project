package com.example.project.dto;

import com.example.project.entity.ConditionStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RoomEquipmentRequest(
        @NotNull @Min(value = 1, message = "כמות של 1 לפחות") Integer quantity,
        @NotNull(message = "יש לבחור מצב") ConditionStatus conditionStatus) {
}
