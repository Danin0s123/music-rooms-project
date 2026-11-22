package com.example.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "equipment_id")
    private Integer id;

    @Column(name = "equipment_name", nullable = false, unique = true, length = 100)
    private String equipmentName;

    /** כמות כוללת במלאי האקדמיה */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /** הצד השני של קשר רבים-לרבים עם חדרים */
    @OneToMany(mappedBy = "equipment")
    @Builder.Default
    private List<RoomEquipment> rooms = new ArrayList<>();
}
