package com.example.project.repository;

import com.example.project.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Integer> {

    List<Equipment> findByEquipmentNameContaining(String name);

    boolean existsByEquipmentName(String equipmentName);
}
