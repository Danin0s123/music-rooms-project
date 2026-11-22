package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Integer id;

    @Column(name = "room_name", nullable = false, unique = true, length = 100)
    private String roomName;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "acoustics", length = 100)
    private String acoustics;

    @Column(name = "is_active", nullable = false, columnDefinition = "TINYINT(1)")
    private Boolean active;

    /** צד אחד של קשר רבים-לרבים בין חדרים לציוד, דרך טבלת הקישור room_equipment */
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RoomEquipment> equipment = new ArrayList<>();
}
