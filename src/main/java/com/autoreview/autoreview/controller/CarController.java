package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.CarRequest;
import com.autoreview.autoreview.model.Car;
import com.autoreview.autoreview.service.CarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    //Endpoint per la lista e il filtro delle auto 
    @GetMapping
    public List<Car> filter(@RequestParam(required = false) Long brandId,
                            @RequestParam(required = false) Long categoryId,
                            @RequestParam(defaultValue = "year") String sortBy,
                            @RequestParam(defaultValue = "asc") String direction) {
        return carService.filter(brandId, categoryId, sortBy, direction);
    }

    //Endpoint per il dettaglio di una singola auto
    @GetMapping("/{id}")
    public Car getById(@PathVariable Long id) {
        return carService.getById(id);
    }

    //Endpoint per calcolare la media voti dell'auto 
    @GetMapping("/{id}/average-rating")
    public double averageRating(@PathVariable Long id) {
        return carService.averageRating(id);
    }

    @PostMapping
    //Endpoint per creare un'auto, accessibile solo da ADMIN
    //@Valid attiva i controlli del DTO
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Car> create(@Valid @RequestBody CarRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carService.create(request));
    }

    //Endpoint per modificare un'auto, accessibile solo da ADMIN
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Car update(@PathVariable Long id, @Valid @RequestBody CarRequest request) {
        return carService.update(id, request);
    }

    //Endpoint per eliminare un'auto, accessibile solo da ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        carService.delete(id);
        return ResponseEntity.noContent().build();
    }
}