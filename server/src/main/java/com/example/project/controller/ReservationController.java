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

// אין עדכון הזמנה: לפי מסמך הדרישות אפשר רק לבטל
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(auth.getName(), req));
    }

    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMine(Authentication auth) {
        return ResponseEntity.ok(reservationService.getMine(auth.getName()));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Integer id, Authentication auth) {
        return ResponseEntity.ok(reservationService.cancel(auth.getName(), id));
    }
}
