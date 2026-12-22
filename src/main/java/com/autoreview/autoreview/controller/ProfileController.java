package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.ProfileResponse;
import com.autoreview.autoreview.dto.ProfileUpdateRequest;
import com.autoreview.autoreview.model.User;
import com.autoreview.autoreview.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
public class ProfileController {

    private final UserRepository userRepository;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Restituisce i dati del profilo dell'utente loggato (esclusa la password grazie al DTO ProfileResponse)
    @GetMapping
    public ProfileResponse getMe(Authentication authentication) {
        return toResponse(findUser(authentication));
    }

    // Aggiorna solo nome, cognome e avatarUrl dell'utente loggato
    @PutMapping
    public ProfileResponse updateMe(@Valid @RequestBody ProfileUpdateRequest request,
                                    Authentication authentication) {
        User user = findUser(authentication);
        user.setNome(request.nome());
        user.setCognome(request.cognome());
        user.setAvatarUrl(request.avatarUrl());
        userRepository.save(user);
        return toResponse(user);
    }

    // Metodo privato di supporto: evita duplicazione nella ricerca dell'utente dal token JWT
    private User findUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName()).orElseThrow();
    }

    // Metodo privato di mapping: converte User nel DTO ProfileResponse (senza campi sensibili come la password)
    private ProfileResponse toResponse(User user) {
        return new ProfileResponse(user.getId(), user.getNome(), user.getCognome(), user.getEmail(),
                user.getAvatarUrl(), user.getRegistrationDate(), user.getRole().name());
    }
}