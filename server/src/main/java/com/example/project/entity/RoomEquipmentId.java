package com.example.project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

/** מפתח ראשי מורכב של טבלת הקישור: (room_id, equipment_id) */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class RoomEquipmentId implements Serializable {

    @Column(name = "room_id")
    private Integer roomId;

    @Column(name = "equipment_id")
    private Integer equipmentId;
}
