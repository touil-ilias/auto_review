package com.autoreview.autoreview.service;

import com.autoreview.autoreview.dto.AuthResponse;
import com.autoreview.autoreview.dto.LoginRequest;
import com.autoreview.autoreview.dto.RegisterRequest;
import com.autoreview.autoreview.external.BrevoClient;
import com.autoreview.autoreview.model.ExpertUser;
import com.autoreview.autoreview.model.Role;
import com.autoreview.autoreview.model.StandardUser;
import com.autoreview.autoreview.model.User;
import com.autoreview.autoreview.repository.UserRepository;
import com.autoreview.autoreview.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final BrevoClient brevoClient;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil, BrevoClient brevoClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.brevoClient = brevoClient;
    }

    // Metodo 1 : Registrazione 
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email già registrata");
        }

        // Polimorfismo: crea un ExpertUser (con specializzazione e ruolo EXPERT)
        // oppure uno StandardUser (con ruolo STANDARD) in base al flag request.expert()
        User user;
        if (request.expert()) {
            ExpertUser expert = new ExpertUser();
            expert.setSpecialization(request.specialization());
            expert.setRole(Role.EXPERT);
            user = expert;
        } else {
            user = new StandardUser();
            user.setRole(Role.STANDARD);
        }

        // Popola i campi comuni dell'utente e salva nel DB
        user.setNome(request.nome());
        user.setCognome(request.cognome());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRegistrationDate(LocalDate.now());
        userRepository.save(user);

        // Chiama il servizio esterno Brevo per inviare l'email di benvenuto
        brevoClient.sendWelcomeEmail(user.getEmail(), user.getNome());

        return new AuthResponse(jwtUtil.generateToken(user.getEmail()), user.getEmail(), user.getRole().name());
    }

    // Metodo 2 : Login
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Credenziali non valide"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Credenziali non valide");
        }

        return new AuthResponse(jwtUtil.generateToken(user.getEmail()), user.getEmail(), user.getRole().name());
    }
}