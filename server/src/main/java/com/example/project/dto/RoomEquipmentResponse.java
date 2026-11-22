package com.example.project.dto;

import com.example.project.entity.ConditionStatus;
import com.example.project.entity.RoomEquipment;

public record RoomEquipmentResponse(Integer equipmentId, String equipmentName, Integer quantity,
                                    ConditionStatus conditionStatus) {

    public static RoomEquipmentResponse from(RoomEquipment re) {
        return new RoomEquipmentResponse(re.getEquipment().getId(), re.getEquipment().getEquipmentName(),
                re.getQuantity(), re.getConditionStatus());
    }
}
