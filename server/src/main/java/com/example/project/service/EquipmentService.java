package com.example.project.service;

import com.example.project.dto.EquipmentRequest;
import com.example.project.dto.EquipmentResponse;
import com.example.project.entity.Equipment;
import com.example.project.exception.ConflictException;
import com.example.project.exception.NotFoundException;
import com.example.project.repository.EquipmentRepository;
import com.example.project.repository.RoomEquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RoomEquipmentRepository roomEquipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository, RoomEquipmentRepository roomEquipmentRepository) {
        this.equipmentRepository = equipmentRepository;
        this.roomEquipmentRepository = roomEquipmentRepository;
    }

    @Transactional(readOnly = true)
    public List<EquipmentResponse> getAll(String name) {
        List<Equipment> list = (name == null || name.isBlank())
                ? equipmentRepository.findAll()
                : equipmentRepository.findByEquipmentNameContainingIgnoreCaseOrderByEquipmentNameAsc(name.trim());
        return list.stream().map(EquipmentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EquipmentResponse getById(Integer id) {
        return EquipmentResponse.from(findEntity(id));
    }

    @Transactional
    public EquipmentResponse create(EquipmentRequest req) {
        String name = req.equipmentName().trim();
        if (equipmentRepository.existsByEquipmentNameIgnoreCase(name)) {
            throw new ConflictException("כבר קיים ציוד בשם הזה");
        }
        Equipment e = Equipment.builder().equipmentName(name).quantity(req.quantity()).build();
        return EquipmentResponse.from(equipmentRepository.save(e));
    }

    @Transactional
    public EquipmentResponse update(Integer id, EquipmentRequest req) {
        Equipment e = findEntity(id);
        String name = req.equipmentName().trim();
        if (equipmentRepository.existsByEquipmentNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("כבר קיים ציוד בשם הזה");
        }
        e.setEquipmentName(name);
        e.setQuantity(req.quantity());
        return EquipmentResponse.from(e);
    }

    /** ציוד שמשויך לחדר לא נמחק, כדי לא לאבד מידע על החדרים. קודם מסירים אותו מהחדרים */
    @Transactional
    public void delete(Integer id) {
        Equipment e = findEntity(id);
        if (roomEquipmentRepository.existsByEquipmentId(id)) {
            throw new ConflictException("הציוד משויך לחדרים. יש להסיר אותו מהחדרים לפני המחיקה");
        }
        equipmentRepository.delete(e);
    }

    Equipment findEntity(Integer id) {
        return equipmentRepository.findById(id).orElseThrow(() -> new NotFoundException("ציוד " + id + " לא נמצא"));
    }
}
