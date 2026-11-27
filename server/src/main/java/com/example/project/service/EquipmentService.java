package com.example.project.service;

import com.example.project.dto.EquipmentRequest;
import com.example.project.dto.EquipmentResponse;
import com.example.project.entity.Equipment;
import com.example.project.repository.EquipmentRepository;
import com.example.project.repository.RoomEquipmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RoomEquipmentRepository roomEquipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository, RoomEquipmentRepository roomEquipmentRepository) {
        this.equipmentRepository = equipmentRepository;
        this.roomEquipmentRepository = roomEquipmentRepository;
    }

    public List<EquipmentResponse> getAll(String name) {
        List<Equipment> list = (name == null) ? equipmentRepository.findAll()
                : equipmentRepository.findByEquipmentNameContaining(name);
        return list.stream().map(EquipmentResponse::from).toList();
    }

    public EquipmentResponse getById(Integer id) {
        return EquipmentResponse.from(find(id));
    }

    public EquipmentResponse create(EquipmentRequest req) {
        if (equipmentRepository.existsByEquipmentName(req.equipmentName())) {
            throw new ApiException(HttpStatus.CONFLICT, "כבר קיים ציוד בשם הזה");
        }
        Equipment e = Equipment.builder().equipmentName(req.equipmentName()).quantity(req.quantity()).build();
        return EquipmentResponse.from(equipmentRepository.save(e));
    }

    public EquipmentResponse update(Integer id, EquipmentRequest req) {
        Equipment e = find(id);
        e.setEquipmentName(req.equipmentName());
        e.setQuantity(req.quantity());
        return EquipmentResponse.from(equipmentRepository.save(e));
    }

    public void delete(Integer id) {
        find(id);
        if (roomEquipmentRepository.existsByEquipmentId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "הציוד משויך לחדרים ולכן אי אפשר למחוק אותו");
        }
        equipmentRepository.deleteById(id);
    }

    Equipment find(Integer id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "הציוד לא נמצא"));
    }
}
