package com.example.project.dto;

import com.example.project.entity.Equipment;

public record EquipmentResponse(Integer id, String equipmentName, Integer quantity) {

    public static EquipmentResponse from(Equipment e) {
        return new EquipmentResponse(e.getId(), e.getEquipmentName(), e.getQuantity());
    }
}
