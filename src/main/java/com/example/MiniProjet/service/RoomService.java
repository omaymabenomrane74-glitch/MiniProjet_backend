package com.example.MiniProjet.service;

import com.example.MiniProjet.model.Room;
import com.example.MiniProjet.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    public Room addRoom(Room room) {
        if (room == null) {
            throw new RuntimeException("La salle ne peut pas être null");
        }
        if (room.getName() == null || room.getName().trim().isEmpty()) {
            throw new RuntimeException("Le nom de la salle est obligatoire");
        }
        if (room.getCapacity() == null || room.getCapacity() <= 0) {
            throw new RuntimeException("La capacité doit être supérieure à zéro");
        }
        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        Optional<Room> optionalRoom = roomRepository.findById(id);
        if (optionalRoom.isEmpty()) {
            throw new RuntimeException("Salle non trouvée avec ID : " + id);
        }
        return optionalRoom.get();
    }

    public void deleteRoom(Long id) {
        Optional<Room> optionalRoom = roomRepository.findById(id);
        if (optionalRoom.isEmpty()) {
            throw new RuntimeException("Salle non trouvée avec ID : " + id);
        }
        roomRepository.deleteById(id);
    }

    public Room updateRoom(Long id, Room upRoom) {
        Optional<Room> optionalRoom = roomRepository.findById(id);
        if (optionalRoom.isEmpty()) {
            throw new RuntimeException("Salle non trouvée avec ID : " + id);
        }
        if (upRoom == null) {
            throw new RuntimeException("Les informations de la salle sont obligatoires");
        }
        if (upRoom.getName() == null || upRoom.getName().trim().isEmpty()) {
            throw new RuntimeException("Le nom de la salle est obligatoire");
        }
        if (upRoom.getCapacity() == null || upRoom.getCapacity() <= 0) {
            throw new RuntimeException("La capacité doit être supérieure à zéro");
        }

        Room room = optionalRoom.get();
        room.setName(upRoom.getName());
        room.setCapacity(upRoom.getCapacity());
        room.setLocation(upRoom.getLocation());
        room.setDescription(upRoom.getDescription());
        room.setImage(upRoom.getImage());
        if (upRoom.getDisponibilite() != null) {
            room.setDisponibilite(upRoom.getDisponibilite());
        }

        return roomRepository.save(room);
    }
}
