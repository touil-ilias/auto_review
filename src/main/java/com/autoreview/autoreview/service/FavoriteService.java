package com.autoreview.autoreview.service;

import com.autoreview.autoreview.model.Car;
import com.autoreview.autoreview.model.Favorite;
import com.autoreview.autoreview.model.User;
import com.autoreview.autoreview.repository.CarRepository;
import com.autoreview.autoreview.repository.FavoriteRepository;
import com.autoreview.autoreview.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;

    public FavoriteService(FavoriteRepository favoriteRepository, UserRepository userRepository,
                           CarRepository carRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
    }

    // Aggiunge un'auto ai preferiti dell'utente loggato evitando duplicati
    // Chiamato da POST /api/favorites/{carId} in FavoriteController
    public Car add(Long carId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new NoSuchElementException("Auto non trovata"));

        // Evita di salvare due volte la stessa auto nei preferiti dello stesso utente
        if (favoriteRepository.existsByUserIdAndCarId(user.getId(), carId)) {
            throw new IllegalArgumentException("Auto già nei preferiti");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setCar(car);
        favoriteRepository.save(favorite);
        return car;
    }

    // Recupera tutti i record Favorite dell'utente e li trasforma in una lista di Car
    // Chiamato da GET /api/favorites in FavoriteController
    public List<Car> getMine(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        List<Favorite> favorites = favoriteRepository.findByUserId(user.getId());
        List<Car> cars = new ArrayList<>();
        for (Favorite favorite : favorites) {
            cars.add(favorite.getCar());
        }
        return cars;
    }

    // Rimuove un'auto dai preferiti dell'utente
    // Chiamato da DELETE /api/favorites/{carId} in FavoriteController
    @Transactional
    public void remove(Long carId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        favoriteRepository.deleteByUserIdAndCarId(user.getId(), carId);
    }
}