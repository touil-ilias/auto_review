package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.BrandRequest;
import com.autoreview.autoreview.model.Brand;
import com.autoreview.autoreview.repository.BrandRepository;
import com.autoreview.autoreview.repository.CountryRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/brands")
public class BrandController {

    private final BrandRepository brandRepository;
    private final CountryRepository countryRepository;

    public BrandController(BrandRepository brandRepository, CountryRepository countryRepository) {
        this.brandRepository = brandRepository;
        this.countryRepository = countryRepository;
    }

    // Endpoint pubblico: restituisce tutte le marche 
    @GetMapping
    public List<Brand> getAll() {
        return brandRepository.findAll();
    }

    // Endpoint protetto: crea una nuova marca (solo per utenti con ruolo ADMIN)    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Brand> create(@Valid @RequestBody BrandRequest request) {
        Brand brand = new Brand();
        brand.setName(request.name());
        brand.setCountry(countryRepository.findById(request.countryId())
                .orElseThrow(() -> new NoSuchElementException("Paese non trovato")));
        return ResponseEntity.status(HttpStatus.CREATED).body(brandRepository.save(brand));
    }
}