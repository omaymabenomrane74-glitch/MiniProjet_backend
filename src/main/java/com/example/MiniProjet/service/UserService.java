package com.example.MiniProjet.service;

import com.example.MiniProjet.model.User;
import com.example.MiniProjet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new RuntimeException("Utilisateur non trouvé avec ID : " + id);
        }
        userRepository.deleteById(id);
    }
}
