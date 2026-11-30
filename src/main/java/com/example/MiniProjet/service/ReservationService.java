package com.example.MiniProjet.service;

import com.example.MiniProjet.dto.ReservationRequestDto;
import com.example.MiniProjet.exception.BadRequestException;
import com.example.MiniProjet.exception.ConflictException;
import com.example.MiniProjet.exception.ResourceNotFoundException;
import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.Room;
import com.example.MiniProjet.model.StatutReservation;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.repository.ReservationRepository;
import com.example.MiniProjet.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RoomRepository roomRepository;

    public Reservation createReservation(ReservationRequestDto dto, User currentUser) {
        // RG1: La date de fin est strictement postérieure à la date de début, et la date de début est dans le futur
        if (dto.getEndDate().isBefore(dto.getStartDate()) || dto.getEndDate().isEqual(dto.getStartDate())) {
            throw new BadRequestException("La date de fin doit être strictement postérieure à la date de début.");
        }
        if (dto.getStartDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("La date de début doit être dans le futur.");
        }

        // RG3: La réservation concerne une salle existante et active (disponibilite = true)
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Salle introuvable avec l'ID: " + dto.getRoomId()));
        if (!Boolean.TRUE.equals(room.getDisponibilite())) {
            throw new BadRequestException("Cette salle n'est pas disponible pour réservation.");
        }

        // RG4: La capacité de la salle est supérieure ou égale au nombre de participants
        if (dto.getNombreParticipants() != null && dto.getNombreParticipants() > room.getCapacity()) {
            throw new BadRequestException("Le nombre de participants (" + dto.getNombreParticipants()
                    + ") dépasse la capacité de la salle (" + room.getCapacity() + ").");
        }

        // RG2: Détection de chevauchement d'horaires -> HTTP 409 Conflict
        boolean hasConflict = reservationRepository.existsOverlapping(
                dto.getRoomId(), dto.getStartDate(), dto.getEndDate(), null
        );
        if (hasConflict) {
            throw new ConflictException("La salle est déjà réservée sur ce créneau horaire.");
        }

        Reservation res = new Reservation();
        res.setRoom(room);
        res.setUser(currentUser);
        res.setEventName(dto.getEventName());
        res.setNombreParticipants(dto.getNombreParticipants());
        res.setStartDate(dto.getStartDate());
        res.setEndDate(dto.getEndDate());
        res.setStatus(StatutReservation.EN_ATTENTE);

        return reservationRepository.save(res);
    }

    public List<Reservation> getReservationsForUser(User currentUser) {
        if (currentUser.getRole() == Role.ADMIN) {
            return reservationRepository.findAll();
        }
        return reservationRepository.findByUserId(currentUser.getId());
    }

    public Reservation getReservationById(Long id, User currentUser) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'ID: " + id));

        if (currentUser.getRole() != Role.ADMIN && !res.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à consulter cette réservation.");
        }
        return res;
    }

    public Reservation updateReservation(Long id, ReservationRequestDto dto, User currentUser) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'ID: " + id));

        if (currentUser.getRole() != Role.ADMIN && !res.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Vous ne pouvez modifier que vos propres réservations.");
        }

        if (dto.getEndDate().isBefore(dto.getStartDate()) || dto.getEndDate().isEqual(dto.getStartDate())) {
            throw new BadRequestException("La date de fin doit être strictement postérieure à la date de début.");
        }

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Salle introuvable"));

        if (dto.getNombreParticipants() != null && dto.getNombreParticipants() > room.getCapacity()) {
            throw new BadRequestException("Le nombre de participants dépasse la capacité de la salle.");
        }

        boolean hasConflict = reservationRepository.existsOverlapping(
                dto.getRoomId(), dto.getStartDate(), dto.getEndDate(), id
        );
        if (hasConflict) {
            throw new ConflictException("La salle est déjà réservée sur ce créneau horaire.");
        }

        res.setRoom(room);
        res.setEventName(dto.getEventName());
        res.setNombreParticipants(dto.getNombreParticipants());
        res.setStartDate(dto.getStartDate());
        res.setEndDate(dto.getEndDate());

        return reservationRepository.save(res);
    }

    public void cancelReservation(Long id, User currentUser) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));

        if (currentUser.getRole() != Role.ADMIN && !res.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Vous ne pouvez annuler que vos propres réservations.");
        }

        res.setStatus(StatutReservation.ANNULEE);
        reservationRepository.save(res);
    }

    public Reservation updateStatus(Long id, StatutReservation status) {
        Reservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));
        res.setStatus(status);
        return reservationRepository.save(res);
    }

    public boolean checkAvailability(Long roomId, LocalDateTime start, LocalDateTime end) {
        return !reservationRepository.existsOverlapping(roomId, start, end, null);
    }
}
