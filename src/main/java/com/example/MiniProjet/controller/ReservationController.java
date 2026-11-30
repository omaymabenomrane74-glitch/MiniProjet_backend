package com.example.MiniProjet.controller;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.StatutReservation;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    // Récupérer les réservations (USER : les siennes, ADMIN : toutes)
    @GetMapping
    public ResponseEntity<?> getAllReservations(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(reservationService.getReservations(currentUser));
    }

    // Récupérer le détail d'une réservation
    @GetMapping("/{id}")
    public ResponseEntity<?> getReservationById(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        try {
            return ResponseEntity.ok(reservationService.getReservationById(id, currentUser));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // Créer une réservation (201 Created ou 409 Conflict si chevauchement)
    @PostMapping
    public ResponseEntity<?> createReservation(@RequestBody Reservation reservation,
                                               @AuthenticationPrincipal User currentUser) {
        try {
            Reservation created = reservationService.createReservation(reservation, currentUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalStateException e) {
            // Règle RG2 : Conflit de chevauchement -> HTTP 409
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            // Règles RG1, RG3, RG4 -> HTTP 400
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    // Modifier une réservation existante
    @PutMapping("/{id}")
    public ResponseEntity<?> updateReservation(@PathVariable Long id,
                                               @RequestBody Reservation reservation,
                                               @AuthenticationPrincipal User currentUser) {
        try {
            Reservation updated = reservationService.updateReservation(id, reservation, currentUser);
            return ResponseEntity.ok(updated);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    // Annuler une réservation
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelReservation(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        try {
            reservationService.cancelReservation(id, currentUser);
            return ResponseEntity.ok(Map.of("message", "Réservation annulée avec succès"));
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // Valider ou refuser une réservation (ADMIN)
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> validerOuRefuser(@PathVariable Long id, @RequestParam StatutReservation status) {
        try {
            Reservation updated = reservationService.validerOuRefuser(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // Vérifier la disponibilité d'une salle
    @GetMapping("/availability")
    public ResponseEntity<?> checkAvailability(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        boolean available = reservationService.checkAvailability(roomId, start, end);
        return ResponseEntity.ok(Map.of("available", available));
    }
}
