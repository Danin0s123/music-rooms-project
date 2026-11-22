package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * טבלת קישור מפורשת לקשר רבים-לרבים בין rooms ל-equipment.
 * היא ישות בפני עצמה (ולא @ManyToMany פשוט) כי יש לה עמודות משלה: כמות ומצב הציוד בחדר.
 */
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("roomId")
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("equipmentId")
    @JoinColumn(name = "equipment_id")
    private Equipment equipment;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_status", nullable = false)
    private ConditionStatus conditionStatus;
}
