package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.AuthResponse;
import com.autoreview.autoreview.dto.LoginRequest;
import com.autoreview.autoreview.dto.RegisterRequest;
import com.autoreview.autoreview.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Endpoint POST /auth/register: riceve i dati di registrazione in JSON, li valida (@Valid) e restituisce status 201 CREATED
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    // Endpoint POST /auth/login: riceve email e password in JSON, li valida (@Valid) e restituisce status 200 OK con il token
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}