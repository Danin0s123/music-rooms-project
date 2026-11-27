package com.example.project.repository;

import com.example.project.entity.Reservation;
import com.example.project.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

    List<Reservation> findByUserEmailOrderByStartTimeDesc(String email);

    // חפיפה: הזמנה קיימת מתחילה לפני הסוף החדש ונגמרת אחרי ההתחלה החדשה
    boolean existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Integer roomId, ReservationStatus status, LocalDateTime end, LocalDateTime start);

    List<Reservation> findByStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            ReservationStatus status, LocalDateTime end, LocalDateTime start);

    boolean existsByRoomId(Integer roomId);

    boolean existsByUserId(Integer userId);
}
