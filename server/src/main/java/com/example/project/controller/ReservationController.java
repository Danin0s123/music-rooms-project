package com.example.project.controller;

import com.example.project.dto.ReservationRequest;
import com.example.project.dto.ReservationResponse;
import com.example.project.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * הזמנות. אין PUT לעדכון הזמנה: במסמך הדרישות תיקנו את האי-עקביות
 * והשארנו רק ביטול (ואחריו הזמנה חדשה).
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /** דרישה 2: הזמנת חדר. 201 / 400 / 404 / 409 */
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest req,
                                                      Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(auth.getName(), req));
    }

    /** דרישה 4: ההזמנות שלי */
    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMine(Authentication auth) {
        return ResponseEntity.ok(reservationService.getMine(auth.getName()));
    }

    /** מנהל מערכת: כל ההזמנות (אפשר לסנן לפי ?roomId=) */
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAll(@RequestParam(required = false) Integer roomId) {
        return ResponseEntity.ok(reservationService.getAll(roomId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(@PathVariable Integer id, Authentication auth) {
        return ResponseEntity.ok(reservationService.getById(auth.getName(), id));
    }

    /** דרישה 3: ביטול הזמנה ושחרור החדר. 200 / 400 / 403 / 404 / 409 */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Integer id, Authentication auth) {
        return ResponseEntity.ok(reservationService.cancel(auth.getName(), id));
    }
}
