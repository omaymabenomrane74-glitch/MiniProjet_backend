package com.example.MiniProjet.service;

import com.example.MiniProjet.model.Reservation;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.Room;
import com.example.MiniProjet.model.StatutReservation;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.repository.ReservationRepository;
import com.example.MiniProjet.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private RoomRepository roomRepository;

    // Créer une réservation avec vérification des règles de gestion
    public Reservation createReservation(Reservation reservation, User currentUser) {
        if (reservation == null) {
            throw new RuntimeException("La réservation ne peut pas être null");
        }

        // RG1 : Contrôle des dates
        if (reservation.getStartDate() == null || reservation.getEndDate() == null) {
            throw new RuntimeException("Les dates de début et de fin sont obligatoires");
        }
        if (reservation.getEndDate().isBefore(reservation.getStartDate()) || reservation.getEndDate().isEqual(reservation.getStartDate())) {
            throw new RuntimeException("La date de fin doit être strictement postérieure à la date de début");
        }
        if (reservation.getStartDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("La date de début doit être dans le futur");
        }

        // RG3 : Vérification de la salle
        if (reservation.getRoom() == null || reservation.getRoom().getId() == null) {
            throw new RuntimeException("L'identifiant de la salle est obligatoire");
        }
        Long roomId = reservation.getRoom().getId();
        Optional<Room> optionalRoom = roomRepository.findById(roomId);
        if (optionalRoom.isEmpty()) {
            throw new RuntimeException("Salle non trouvée avec ID : " + roomId);
        }
        Room room = optionalRoom.get();
        if (!Boolean.TRUE.equals(room.getDisponibilite())) {
            throw new RuntimeException("Cette salle n'est pas disponible pour réservation");
        }

        // RG4 : Capacité de la salle
        if (reservation.getNombreParticipants() != null && reservation.getNombreParticipants() > room.getCapacity()) {
            throw new RuntimeException("Le nombre de participants (" + reservation.getNombreParticipants() 
                    + ") dépasse la capacité de la salle (" + room.getCapacity() + ")");
        }

        // RG2 : Détection des conflits de réservation (chevauchement)
        boolean hasConflict = reservationRepository.existsOverlapping(
                roomId, reservation.getStartDate(), reservation.getEndDate(), null
        );
        if (hasConflict) {
            throw new IllegalStateException("Salle déjà réservée pour ce créneau horaire");
        }

        // Affectation des valeurs par défaut
        reservation.setRoom(room);
        reservation.setUser(currentUser);
        reservation.setStatus(StatutReservation.EN_ATTENTE);

        return reservationRepository.save(reservation);
    }

    // Récupérer les réservations (toutes pour ADMIN, les siennes pour USER)
    public List<Reservation> getReservations(User currentUser) {
        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            return reservationRepository.findAll();
        }
        return reservationRepository.findByUserId(currentUser.getId());
    }

    // Récupérer une réservation par ID
    public Reservation getReservationById(Long id, User currentUser) {
        Optional<Reservation> optional = reservationRepository.findById(id);
        if (optional.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée avec ID : " + id);
        }
        Reservation res = optional.get();
        if (currentUser.getRole() != Role.ADMIN && !res.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Vous n'êtes pas autorisé à consulter cette réservation");
        }
        return res;
    }

    // Modifier une réservation
    public Reservation updateReservation(Long id, Reservation updatedReservation, User currentUser) {
        Optional<Reservation> optional = reservationRepository.findById(id);
        if (optional.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée avec ID : " + id);
        }
        Reservation existing = optional.get();

        if (currentUser.getRole() != Role.ADMIN && !existing.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Vous ne pouvez modifier que vos propres réservations");
        }

        if (updatedReservation.getEndDate().isBefore(updatedReservation.getStartDate())) {
            throw new RuntimeException("La date de fin doit être postérieure à la date de début");
        }

        Long roomId = (updatedReservation.getRoom() != null && updatedReservation.getRoom().getId() != null)
                ? updatedReservation.getRoom().getId()
                : existing.getRoom().getId();

        boolean hasConflict = reservationRepository.existsOverlapping(
                roomId, updatedReservation.getStartDate(), updatedReservation.getEndDate(), id
        );
        if (hasConflict) {
            throw new IllegalStateException("Salle déjà réservée pour ce créneau horaire");
        }

        existing.setEventName(updatedReservation.getEventName());
        existing.setNombreParticipants(updatedReservation.getNombreParticipants());
        existing.setStartDate(updatedReservation.getStartDate());
        existing.setEndDate(updatedReservation.getEndDate());

        return reservationRepository.save(existing);
    }

    // Annuler une réservation (USER ou ADMIN)
    public void cancelReservation(Long id, User currentUser) {
        Optional<Reservation> optional = reservationRepository.findById(id);
        if (optional.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée avec ID : " + id);
        }
        Reservation res = optional.get();
        if (currentUser.getRole() != Role.ADMIN && !res.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("Vous ne pouvez annuler que vos propres réservations");
        }
        res.setStatus(StatutReservation.ANNULEE);
        reservationRepository.save(res);
    }

    // Valider ou refuser une réservation (ADMIN)
    public Reservation validerOuRefuser(Long id, StatutReservation status) {
        Optional<Reservation> optional = reservationRepository.findById(id);
        if (optional.isEmpty()) {
            throw new RuntimeException("Réservation non trouvée avec ID : " + id);
        }
        Reservation res = optional.get();
        res.setStatus(status);
        return reservationRepository.save(res);
    }

    // Vérifier la disponibilité d'une salle
    public boolean checkAvailability(Long roomId, LocalDateTime start, LocalDateTime end) {
        return !reservationRepository.existsOverlapping(roomId, start, end, null);
    }
}
