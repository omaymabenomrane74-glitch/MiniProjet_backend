package com.example.MiniProjet.service;

import com.example.MiniProjet.dto.AuthResponse;
import com.example.MiniProjet.dto.LoginRequest;
import com.example.MiniProjet.dto.RegisterRequest;
import com.example.MiniProjet.exception.BadRequestException;
import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.User;
import com.example.MiniProjet.repository.UserRepository;
import com.example.MiniProjet.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
            throw new BadRequestException("Cet email est déjà utilisé.");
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
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new BadRequestException("Identifiants incorrects"));

        String token = jwtService.generateToken(user, user.getRole().name());
        return new AuthResponse(token, user.getRole().name(), user.getEmail(), user.getNom(), user.getPrenom());
    }
}
