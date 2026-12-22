package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.NameRequest;
import com.autoreview.autoreview.model.Country;
import com.autoreview.autoreview.repository.CountryRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/countries")
public class CountryController {

    private final CountryRepository countryRepository;

    public CountryController(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    // Endpoint pubblico: restituisce tutti i paesi
    @GetMapping
    public List<Country> getAll() {
        return countryRepository.findAll();
    }

    // Endpoint protetto: crea un nuovo paese (solo per utenti con ruolo ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Country> create(@Valid @RequestBody NameRequest request) {
        Country country = new Country();
        country.setName(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(countryRepository.save(country));
    }
}