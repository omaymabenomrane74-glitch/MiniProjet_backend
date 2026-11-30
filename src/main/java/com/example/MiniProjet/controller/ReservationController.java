package com.example.MiniProjet.controller;

import com.example.MiniProjet.dto.ReservationRequestDto;
import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.StatutReservation;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @GetMapping
    public List<Reservation> getAll(@AuthenticationPrincipal User currentUser) {
        return reservationService.getReservationsForUser(currentUser);
    }

    @GetMapping("/{id}")
    public Reservation getById(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        return reservationService.getReservationById(id, currentUser);
    }

    @PostMapping
    public ResponseEntity<Reservation> create(@Valid @RequestBody ReservationRequestDto dto,
                                              @AuthenticationPrincipal User currentUser) {
        Reservation created = reservationService.createReservation(dto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Reservation update(@PathVariable Long id,
                              @Valid @RequestBody ReservationRequestDto dto,
                              @AuthenticationPrincipal User currentUser) {
        return reservationService.updateReservation(id, dto, currentUser);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        reservationService.cancelReservation(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Reservation changeStatus(@PathVariable Long id, @RequestParam StatutReservation status) {
        return reservationService.updateStatus(id, status);
    }

    @GetMapping("/availability")
    public ResponseEntity<Map<String, Boolean>> checkAvailability(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        boolean available = reservationService.checkAvailability(roomId, start, end);
        return ResponseEntity.ok(Map.of("available", available));
    }
}
