package com.example.project.service;

import com.example.project.dto.RoomEquipmentRequest;
import com.example.project.dto.RoomRequest;
import com.example.project.dto.RoomResponse;
import com.example.project.entity.*;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ConflictException;
import com.example.project.exception.NotFoundException;
import com.example.project.repository.ReservationRepository;
import com.example.project.repository.RoomEquipmentRepository;
import com.example.project.repository.RoomRepository;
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
    public List<RoomResponse> getAll(String acoustics, boolean onlyActive) {
        List<Room> rooms;
        if (acoustics != null && !acoustics.isBlank()) {
            rooms = roomRepository.findByAcousticsContainingIgnoreCaseOrderByRoomNameAsc(acoustics.trim());
        } else if (onlyActive) {
            rooms = roomRepository.findByActiveTrueOrderByRoomNameAsc();
        } else {
            rooms = roomRepository.findAll();
        }
        return rooms.stream()
                .filter(r -> !onlyActive || Boolean.TRUE.equals(r.getActive()))
                .map(RoomResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RoomResponse getById(Integer id) {
        return RoomResponse.from(findEntity(id));
    }

    /**
     * דרישת משתמש 1 + 5: חדרים פנויים בטווח זמן, עם סינון אופציונלי לפי ציוד ואקוסטיקה.
     * חדר פנוי = פעיל, ואין לו הזמנה פעילה שחופפת לטווח.
     */
    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailable(LocalDateTime start, LocalDateTime end, Integer equipmentId,
                                           String acoustics) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BadRequestException("שעת הסיום חייבת להיות אחרי שעת ההתחלה");
        }
        Set<Integer> busyRoomIds = reservationRepository
                .findByStatusAndStartTimeLessThanAndEndTimeGreaterThan(ReservationStatus.ACTIVE, end, start)
                .stream().map(r -> r.getRoom().getId()).collect(Collectors.toSet());

        Set<Integer> withEquipment = null;
        if (equipmentId != null) {
            equipmentService.findEntity(equipmentId); // 404 אם הציוד לא קיים
            withEquipment = roomEquipmentRepository
                    .findByEquipmentIdAndConditionStatus(equipmentId, ConditionStatus.WORKING)
                    .stream().map(re -> re.getRoom().getId()).collect(Collectors.toSet());
        }
        final Set<Integer> equipmentFilter = withEquipment;
        String acousticsFilter = acoustics == null ? "" : acoustics.trim().toLowerCase();

        return roomRepository.findByActiveTrueOrderByRoomNameAsc().stream()
                .filter(r -> !busyRoomIds.contains(r.getId()))
                .filter(r -> equipmentFilter == null || equipmentFilter.contains(r.getId()))
                .filter(r -> acousticsFilter.isEmpty()
                        || (r.getAcoustics() != null && r.getAcoustics().toLowerCase().contains(acousticsFilter)))
                .map(RoomResponse::from)
                .toList();
    }

    @Transactional
    public RoomResponse create(RoomRequest req) {
        String name = req.roomName().trim();
        if (roomRepository.existsByRoomNameIgnoreCase(name)) {
            throw new ConflictException("כבר קיים חדר בשם הזה");
        }
        Room room = Room.builder()
                .roomName(name)
                .capacity(req.capacity())
                .acoustics(req.acoustics())
                .active(req.active() == null || req.active())
                .build();
        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse update(Integer id, RoomRequest req) {
        Room room = findEntity(id);
        String name = req.roomName().trim();
        if (roomRepository.existsByRoomNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("כבר קיים חדר בשם הזה");
        }
        room.setRoomName(name);
        room.setCapacity(req.capacity());
        room.setAcoustics(req.acoustics());
        if (req.active() != null) {
            room.setActive(req.active());
        }
        return RoomResponse.from(room);
    }

    /**
     * מחיקת חדר מוחקת גם את שורות הציוד שלו (cascade).
     * חדר שיש לו הזמנות לא נמחק, כדי לשמור היסטוריה. במקום זה משביתים אותו (active=false).
     */
    @Transactional
    public void delete(Integer id) {
        Room room = findEntity(id);
        if (reservationRepository.existsByRoomId(id)) {
            throw new ConflictException("לחדר יש הזמנות. אפשר להשבית אותו במקום למחוק");
        }
        roomRepository.delete(room);
    }

    /** דרישת מערכת 5.2: הוספה או עדכון של ציוד בחדר, כולל מצב (תקין / חסר / בתיקון) */
    @Transactional
    public RoomResponse setEquipment(Integer roomId, Integer equipmentId, RoomEquipmentRequest req) {
        Room room = findEntity(roomId);
        Equipment equipment = equipmentService.findEntity(equipmentId);
        RoomEquipment re = room.getEquipment().stream()
                .filter(x -> x.getEquipment().getId().equals(equipmentId))
                .findFirst()
                .orElse(null);
        if (re == null) {
            // שורה חדשה בטבלת הקישור. נשמרת דרך cascade מהחדר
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

    @Transactional
    public void removeEquipment(Integer roomId, Integer equipmentId) {
        Room room = findEntity(roomId);
        boolean removed = room.getEquipment().removeIf(x -> x.getEquipment().getId().equals(equipmentId));
        if (!removed) {
            throw new NotFoundException("הציוד לא משויך לחדר הזה");
        }
    }

    Room findEntity(Integer id) {
        return roomRepository.findById(id).orElseThrow(() -> new NotFoundException("חדר " + id + " לא נמצא"));
    }
}
