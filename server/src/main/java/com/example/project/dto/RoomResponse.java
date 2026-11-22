package com.example.project.dto;

import com.example.project.entity.Room;

import java.util.List;

public record RoomResponse(Integer id, String roomName, Integer capacity, String acoustics, boolean active,
                           List<RoomEquipmentResponse> equipment) {

    public static RoomResponse from(Room room) {
        return new RoomResponse(room.getId(), room.getRoomName(), room.getCapacity(), room.getAcoustics(),
                Boolean.TRUE.equals(room.getActive()),
                room.getEquipment().stream().map(RoomEquipmentResponse::from).toList());
    }
}
