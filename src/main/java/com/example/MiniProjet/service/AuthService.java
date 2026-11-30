package com.example.MiniProjet.service;

import com.example.MiniProjet.dto.AuthResponse;
import com.example.MiniProjet.dto.LoginRequest;
import com.example.MiniProjet.dto.RegisterRequest;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.repository.UserRepository;
import com.example.MiniProjet.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        User user = new User(
                req.getNom(),
                req.getPrenom(),
                req.getEmail(),
                passwordEncoder.encode(req.getPassword()),
                Role.USER
        );
        userRepository.save(user);

        String token = jwtService.generateToken(user, user.getRole().name());
        return new AuthResponse(token, user.getRole().name(), user.getEmail(), user.getNom(), user.getPrenom());
    }

    public AuthResponse login(LoginRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
            );
        } catch (Exception e) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        String token = jwtService.generateToken(user, user.getRole().name());
        return new AuthResponse(token, user.getRole().name(), user.getEmail(), user.getNom(), user.getPrenom());
    }
}
