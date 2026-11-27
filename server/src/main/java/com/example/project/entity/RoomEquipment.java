package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;

// טבלת קישור לקשר רבים-לרבים בין חדרים לציוד, עם כמות ומצב הציוד בחדר
@Entity
@Table(name = "room_equipment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomEquipment {

    @EmbeddedId
    @Builder.Default
    private RoomEquipmentId id = new RoomEquipmentId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roomId")
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("equipmentId")
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    @Column(nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_status", nullable = false)
    private ConditionStatus conditionStatus;
}
