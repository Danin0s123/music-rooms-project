package com.example.project.service;

import com.example.project.dto.ReservationRequest;
import com.example.project.dto.ReservationResponse;
import com.example.project.entity.*;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ConflictException;
import com.example.project.exception.ForbiddenException;
import com.example.project.exception.NotFoundException;
import com.example.project.repository.ReservationRepository;
import com.example.project.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** כל הכללים העסקיים של הזמנות חדרים */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UserService userService;
    private final int maxHours;
    private final int cancelDeadlineMinutes;

    public ReservationService(ReservationRepository reservationRepository, RoomRepository roomRepository,
                              UserService userService,
                              @Value("${app.booking.max-hours:3}") int maxHours,
                              @Value("${app.booking.cancel-deadline-minutes:60}") int cancelDeadlineMinutes) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.userService = userService;
        this.maxHours = maxHours;
        this.cancelDeadlineMinutes = cancelDeadlineMinutes;
    }

    /** דרישת משתמש 2: הזמנת חדר מראש ונעילתו */
    @Transactional
    public ReservationResponse create(String email, ReservationRequest req) {
        LocalDateTime start = req.startTime();
        LocalDateTime end = req.endTime();
        if (!end.isAfter(start)) {
            throw new BadRequestException("שעת הסיום חייבת להיות אחרי שעת ההתחלה");
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new BadRequestException("אפשר להזמין רק לזמן עתידי");
        }
        if (Duration.between(start, end).toMinutes() > maxHours * 60L) {
            throw new BadRequestException("משך הזמנה מקסימלי הוא " + maxHours + " שעות");
        }

        // נעילת שורת החדר עד סוף הטרנזקציה: שתי הזמנות במקביל לאותו חדר ייבדקו אחת אחרי השנייה
        Room room = roomRepository.findWithLockById(req.roomId())
                .orElseThrow(() -> new NotFoundException("חדר " + req.roomId() + " לא נמצא"));
        if (!Boolean.TRUE.equals(room.getActive())) {
            throw new BadRequestException("החדר לא פעיל כרגע");
        }
        User user = userService.findEntityByEmail(email);

        if (reservationRepository.existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                room.getId(), ReservationStatus.ACTIVE, end, start)) {
            throw new ConflictException("החדר כבר תפוס בזמן הזה");
        }
        if (reservationRepository.existsByUserIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                user.getId(), ReservationStatus.ACTIVE, end, start)) {
            throw new ConflictException("כבר יש לך הזמנה אחרת שחופפת לזמן הזה");
        }

        Reservation r = Reservation.builder()
                .user(user)
                .room(room)
                .startTime(start)
                .endTime(end)
                .status(ReservationStatus.ACTIVE)
                .build();
        return ReservationResponse.from(reservationRepository.save(r));
    }

    /** דרישת משתמש 4: ההזמנות של המשתמש המחובר */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMine(String email) {
        return reservationRepository.findByUserEmailIgnoreCaseOrderByStartTimeDesc(email).stream()
                .map(ReservationResponse::from).toList();
    }

    /** מנהל מערכת: כל ההזמנות, או ההזמנות של חדר מסוים */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getAll(Integer roomId) {
        List<Reservation> list = roomId == null
                ? reservationRepository.findAllByOrderByStartTimeDesc()
                : reservationRepository.findByRoomIdOrderByStartTimeDesc(roomId);
        return list.stream().map(ReservationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse getById(String email, Integer id) {
        Reservation r = findEntity(id);
        checkOwnerOrAdmin(email, r);
        return ReservationResponse.from(r);
    }

    /**
     * דרישת משתמש 3: ביטול הזמנה ושחרור החדר.
     * רק בעל ההזמנה או מנהל מערכת. משתמש רגיל יכול לבטל עד X דקות לפני תחילת ההזמנה.
     * ההזמנה לא נמחקת אלא מסומנת CANCELLED, כדי לשמור היסטוריה.
     */
    @Transactional
    public ReservationResponse cancel(String email, Integer id) {
        Reservation r = findEntity(id);
        boolean admin = checkOwnerOrAdmin(email, r);
        if (r.getStatus() == ReservationStatus.CANCELLED) {
            throw new ConflictException("ההזמנה כבר בוטלה");
        }
        if (!admin && LocalDateTime.now().isAfter(r.getStartTime().minusMinutes(cancelDeadlineMinutes))) {
            throw new BadRequestException("אפשר לבטל עד " + cancelDeadlineMinutes + " דקות לפני תחילת ההזמנה");
        }
        r.setStatus(ReservationStatus.CANCELLED);
        return ReservationResponse.from(r);
    }

    /** מחזיר true אם המשתמש הוא מנהל. זורק 403 אם הוא לא בעל ההזמנה ולא מנהל */
    private boolean checkOwnerOrAdmin(String email, Reservation r) {
        User user = userService.findEntityByEmail(email);
        boolean admin = user.getRole() == Role.ADMIN;
        if (!admin && !r.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("אפשר לצפות ולבטל רק הזמנות שלך");
        }
        return admin;
    }

    private Reservation findEntity(Integer id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("הזמנה " + id + " לא נמצאה"));
    }
}
