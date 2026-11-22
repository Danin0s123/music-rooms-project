package com.example.project.dto;

import com.example.project.entity.ConditionStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RoomEquipmentRequest(
        @NotNull(message = "כמות היא שדה חובה")
        @Min(value = 1, message = "כמות מינימלית היא 1")
        Integer quantity,

        @NotNull(message = "מצב הציוד הוא שדה חובה")
        ConditionStatus conditionStatus
) {
}
