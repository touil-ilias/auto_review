package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.model.Car;
import com.autoreview.autoreview.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Aggiunge l'auto (carId) ai preferiti dell'utente loggato e restituisce HTTP 201 Created
    @PostMapping("/{carId}")
    public ResponseEntity<Car> add(@PathVariable Long carId, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoriteService.add(carId, authentication.getName()));
    }

    // Restituisce tutte le auto preferite dell'utente loggato (HTTP 200 OK)
    @GetMapping
    public List<Car> getMine(Authentication authentication) {
        return favoriteService.getMine(authentication.getName());
    }

    // Rimuove l'auto (carId) dai preferiti dell'utente loggato e restituisce HTTP 204 No Content
    @DeleteMapping("/{carId}")
    public ResponseEntity<Void> remove(@PathVariable Long carId, Authentication authentication) {
        favoriteService.remove(carId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}