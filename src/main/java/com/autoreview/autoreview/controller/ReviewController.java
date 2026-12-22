package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.ReviewRequest;
import com.autoreview.autoreview.dto.ReviewResponse;
import com.autoreview.autoreview.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Endpoint per creare una nuova recensione (accessibile a qualsiasi utente autenticato)
    @PostMapping("/reviews")
    public ResponseEntity<ReviewResponse> create(@Valid @RequestBody ReviewRequest request,
                                                 Authentication authentication) {
        // authentication.getName() legge l'email salvata nel SecurityContext dal JwtFilter
        // Così l'utente non può falsificare l'autore nel JSON della richiesta
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.create(request, authentication.getName()));
    }

    // Endpoint pubblico per leggere tutte le recensioni di una specifica auto
    @GetMapping("/cars/{carId}/reviews")
    public List<ReviewResponse> getByCar(@PathVariable Long carId) {
        return reviewService.getByCar(carId);
    }

    // Endpoint riservato solo a EXPERT o ADMIN per certificare una recensione (verified = true)
    @PutMapping("/reviews/{id}/verify")
    @PreAuthorize("hasAnyRole('EXPERT','ADMIN')")
    public ReviewResponse verify(@PathVariable Long id) {
        return reviewService.verify(id);
    }
}