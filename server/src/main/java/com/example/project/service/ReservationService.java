package com.example.project.service;

import com.example.project.dto.ReservationRequest;
import com.example.project.dto.ReservationResponse;
import com.example.project.entity.*;
import com.example.project.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    // מתוך התיקונים במסמך הדרישות
    private static final int MAX_HOURS = 3;
    private static final int CANCEL_DEADLINE_MINUTES = 60;

    private final ReservationRepository reservationRepository;
    private final RoomService roomService;
    private final UserService userService;

    public ReservationService(ReservationRepository reservationRepository, RoomService roomService,
                              UserService userService) {
        this.reservationRepository = reservationRepository;
        this.roomService = roomService;
        this.userService = userService;
    }

    // דרישה 2: הזמנת חדר
    @Transactional
    public ReservationResponse create(String email, ReservationRequest req) {
        LocalDateTime start = req.startTime();
        LocalDateTime end = req.endTime();
        if (!end.isAfter(start)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "שעת הסיום חייבת להיות אחרי שעת ההתחלה");
        }
        if (start.isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "אפשר להזמין רק לזמן עתידי");
        }
        if (Duration.between(start, end).toMinutes() > MAX_HOURS * 60) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "משך הזמנה מקסימלי הוא " + MAX_HOURS + " שעות");
        }
        Room room = roomService.find(req.roomId());
        if (!room.getActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "החדר לא פעיל");
        }
        if (reservationRepository.existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                room.getId(), ReservationStatus.ACTIVE, end, start)) {
            throw new ApiException(HttpStatus.CONFLICT, "החדר כבר תפוס בזמן הזה");
        }
        Reservation r = Reservation.builder()
                .user(userService.findByEmail(email))
                .room(room)
                .startTime(start)
                .endTime(end)
                .status(ReservationStatus.ACTIVE)
                .build();
        return ReservationResponse.from(reservationRepository.save(r));
    }

    // דרישה 4: ההזמנות שלי
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMine(String email) {
        return reservationRepository.findByUserEmailOrderByStartTimeDesc(email).stream()
                .map(ReservationResponse::from).toList();
    }

    // דרישה 3: ביטול הזמנה. רק בעל ההזמנה (או מנהל), ועד שעה לפני ההתחלה
    @Transactional
    public ReservationResponse cancel(String email, Integer id) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ההזמנה לא נמצאה"));
        User user = userService.findByEmail(email);
        boolean admin = user.getRole() == Role.ADMIN;
        if (!admin && !r.getUser().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "אפשר לבטל רק הזמנות שלך");
        }
        if (r.getStatus() == ReservationStatus.CANCELLED) {
            throw new ApiException(HttpStatus.CONFLICT, "ההזמנה כבר בוטלה");
        }
        if (!admin && LocalDateTime.now().isAfter(r.getStartTime().minusMinutes(CANCEL_DEADLINE_MINUTES))) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "אפשר לבטל עד " + CANCEL_DEADLINE_MINUTES + " דקות לפני תחילת ההזמנה");
        }
        r.setStatus(ReservationStatus.CANCELLED); // לא מוחקים, כדי לשמור היסטוריה
        return ReservationResponse.from(r);
    }
}
