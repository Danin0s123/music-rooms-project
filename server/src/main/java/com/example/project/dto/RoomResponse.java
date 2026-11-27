package com.example.project.dto;

import com.example.project.entity.ConditionStatus;
import com.example.project.entity.Room;

import java.util.List;

public record RoomResponse(Integer id, String roomName, Integer capacity, String acoustics, Boolean active,
                           List<EquipmentInRoom> equipment) {

    public record EquipmentInRoom(Integer equipmentId, String equipmentName, Integer quantity,
                                  ConditionStatus conditionStatus) {
    }

    public static RoomResponse from(Room r) {
        List<EquipmentInRoom> eq = r.getEquipment().stream()
                .map(e -> new EquipmentInRoom(e.getEquipment().getId(), e.getEquipment().getEquipmentName(),
                        e.getQuantity(), e.getConditionStatus()))
                .toList();
        return new RoomResponse(r.getId(), r.getRoomName(), r.getCapacity(), r.getAcoustics(), r.getActive(), eq);
    }
}
