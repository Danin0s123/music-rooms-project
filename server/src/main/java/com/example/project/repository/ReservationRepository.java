package com.example.project.repository;

import com.example.project.entity.Reservation;
import com.example.project.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

    List<Reservation> findByUserEmailIgnoreCaseOrderByStartTimeDesc(String email);

    List<Reservation> findByRoomIdOrderByStartTimeDesc(Integer roomId);

    List<Reservation> findAllByOrderByStartTimeDesc();

    /**
     * חפיפה בין [start, end) לבין הזמנה קיימת: הזמנה קיימת מתחילה לפני הסוף החדש
     * ומסתיימת אחרי ההתחלה החדשה.
     */
    boolean existsByRoomIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Integer roomId, ReservationStatus status, LocalDateTime end, LocalDateTime start);

    boolean existsByUserIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Integer userId, ReservationStatus status, LocalDateTime end, LocalDateTime start);

    /** כל ההזמנות הפעילות שחופפות לטווח, לחישוב חדרים פנויים */
    List<Reservation> findByStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            ReservationStatus status, LocalDateTime end, LocalDateTime start);

    boolean existsByRoomId(Integer roomId);

    boolean existsByUserId(Integer userId);
}
