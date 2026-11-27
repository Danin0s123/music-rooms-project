package com.example.project.service;

import com.example.project.dto.RoomEquipmentRequest;
import com.example.project.dto.RoomRequest;
import com.example.project.dto.RoomResponse;
import com.example.project.entity.*;
import com.example.project.repository.ReservationRepository;
import com.example.project.repository.RoomEquipmentRepository;
import com.example.project.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomEquipmentRepository roomEquipmentRepository;
    private final ReservationRepository reservationRepository;
    private final EquipmentService equipmentService;

    public RoomService(RoomRepository roomRepository, RoomEquipmentRepository roomEquipmentRepository,
                       ReservationRepository reservationRepository, EquipmentService equipmentService) {
        this.roomRepository = roomRepository;
        this.roomEquipmentRepository = roomEquipmentRepository;
        this.reservationRepository = reservationRepository;
        this.equipmentService = equipmentService;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getAll(String acoustics) {
        List<Room> rooms = (acoustics == null) ? roomRepository.findAll()
                : roomRepository.findByAcousticsContaining(acoustics);
        return rooms.stream().map(RoomResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse getById(Integer id) {
        return RoomResponse.from(find(id));
    }

    // דרישות 1 ו-5: חדרים פעילים בלי הזמנה חופפת, ואם נבחר ציוד - רק חדרים שהציוד בהם תקין
    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailable(LocalDateTime start, LocalDateTime end, Integer equipmentId) {
        if (!end.isAfter(start)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "שעת הסיום חייבת להיות אחרי שעת ההתחלה");
        }
        Set<Integer> busy = reservationRepository
                .findByStatusAndStartTimeLessThanAndEndTimeGreaterThan(ReservationStatus.ACTIVE, end, start)
                .stream().map(r -> r.getRoom().getId()).collect(Collectors.toSet());

        Set<Integer> withEquipment = equipmentId == null ? null : roomEquipmentRepository
                .findByEquipmentIdAndConditionStatus(equipmentId, ConditionStatus.WORKING)
                .stream().map(re -> re.getRoom().getId()).collect(Collectors.toSet());

        return roomRepository.findByActiveTrue().stream()
                .filter(r -> !busy.contains(r.getId()))
                .filter(r -> withEquipment == null || withEquipment.contains(r.getId()))
                .map(RoomResponse::from)
                .toList();
    }

    @Transactional
    public RoomResponse create(RoomRequest req) {
        if (roomRepository.existsByRoomName(req.roomName())) {
            throw new ApiException(HttpStatus.CONFLICT, "כבר קיים חדר בשם הזה");
        }
        Room room = Room.builder()
                .roomName(req.roomName())
                .capacity(req.capacity())
                .acoustics(req.acoustics())
                .active(req.active() == null || req.active())
                .build();
        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse update(Integer id, RoomRequest req) {
        Room room = find(id);
        room.setRoomName(req.roomName());
        room.setCapacity(req.capacity());
        room.setAcoustics(req.acoustics());
        if (req.active() != null) {
            room.setActive(req.active());
        }
        return RoomResponse.from(room);
    }

    // חדר עם הזמנות לא נמחק (כדי לשמור היסטוריה). שורות הציוד שלו נמחקות איתו
    @Transactional
    public void delete(Integer id) {
        Room room = find(id);
        if (reservationRepository.existsByRoomId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "לחדר יש הזמנות. אפשר להשבית אותו במקום למחוק");
        }
        roomRepository.delete(room);
    }

    // דרישת מערכת 5.2: הוספת ציוד לחדר או עדכון המצב שלו (תקין / חסר / בתיקון)
    @Transactional
    public RoomResponse setEquipment(Integer roomId, Integer equipmentId, RoomEquipmentRequest req) {
        Room room = find(roomId);
        Equipment equipment = equipmentService.find(equipmentId);
        RoomEquipment re = room.getEquipment().stream()
                .filter(x -> x.getEquipment().getId().equals(equipmentId))
                .findFirst()
                .orElse(null);
        if (re == null) {
            re = RoomEquipment.builder()
                    .id(new RoomEquipmentId(roomId, equipmentId))
                    .room(room)
                    .equipment(equipment)
                    .build();
            room.getEquipment().add(re);
        }
        re.setQuantity(req.quantity());
        re.setConditionStatus(req.conditionStatus());
        return RoomResponse.from(room);
    }

    Room find(Integer id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "החדר לא נמצא"));
    }
}
