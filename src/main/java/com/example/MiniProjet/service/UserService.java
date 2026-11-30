package com.example.MiniProjet.service;

import com.example.MiniProjet.exception.ResourceNotFoundException;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Utilisateur introuvable avec l'ID: " + id);
        }
        userRepository.deleteById(id);
    }
}
