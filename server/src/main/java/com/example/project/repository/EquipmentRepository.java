package com.example.project.repository;

import com.example.project.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Integer> {

    List<Equipment> findByEquipmentNameContainingIgnoreCaseOrderByEquipmentNameAsc(String name);

    boolean existsByEquipmentNameIgnoreCase(String equipmentName);

    boolean existsByEquipmentNameIgnoreCaseAndIdNot(String equipmentName, Integer id);
}
