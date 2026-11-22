package com.example.project.dto;

import com.example.project.entity.Reservation;
import com.example.project.entity.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponse(Integer id, Integer roomId, String roomName, Integer userId, String userFullName,
                                  LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status) {

    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(r.getId(), r.getRoom().getId(), r.getRoom().getRoomName(),
                r.getUser().getId(), r.getUser().getFullName(), r.getStartTime(), r.getEndTime(), r.getStatus());
    }
}
