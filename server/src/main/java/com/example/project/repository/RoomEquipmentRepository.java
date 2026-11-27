package com.example.project.repository;

import com.example.project.entity.ConditionStatus;
import com.example.project.entity.RoomEquipment;
import com.example.project.entity.RoomEquipmentId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomEquipmentRepository extends JpaRepository<RoomEquipment, RoomEquipmentId> {

    // חדרים שיש בהם ציוד מסוים במצב תקין
    List<RoomEquipment> findByEquipmentIdAndConditionStatus(Integer equipmentId, ConditionStatus status);

    boolean existsByEquipmentId(Integer equipmentId);
}
