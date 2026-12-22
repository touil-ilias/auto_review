package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.NameRequest;
import com.autoreview.autoreview.model.Category;
import com.autoreview.autoreview.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    //Endpoint pubblico: restituisce tutte le categorie
    @GetMapping
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    //Endpoint protetto: crea una nuova categoria (solo per utenti con ruolo ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> create(@Valid @RequestBody NameRequest request) {
        Category category = new Category();
        category.setName(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryRepository.save(category));
    }
}