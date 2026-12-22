package com.autoreview.autoreview.service;

import com.autoreview.autoreview.dto.CarRequest;
import com.autoreview.autoreview.external.ApiNinjasClient;
import com.autoreview.autoreview.model.Car;
import com.autoreview.autoreview.repository.BrandRepository;
import com.autoreview.autoreview.repository.CarRepository;
import com.autoreview.autoreview.repository.CategoryRepository;
import com.autoreview.autoreview.repository.ReviewRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final ApiNinjasClient apiNinjasClient;

    public CarService(CarRepository carRepository, BrandRepository brandRepository,
                      CategoryRepository categoryRepository, ReviewRepository reviewRepository,
                      ApiNinjasClient apiNinjasClient) {
        this.carRepository = carRepository;
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
        this.reviewRepository = reviewRepository;
        this.apiNinjasClient = apiNinjasClient;
    }

    //Metodo per filtrare le auto in base a brand, categoria e ordinamento 
    //Chiamato dall'enpoint GET /api/cars in CarController
    public List<Car> filter(Long brandId, Long categoryId, String sortBy, String direction) {
        //Whitelist del campo di ordinamento, accetta solo "model" o "year" evitadno errori o injection
        String field = "model".equals(sortBy) ? "model" : "year";
        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();
        return carRepository.filter(brandId, categoryId, sort);
    }

    // Cerca una singola auto per ID; se non esiste lancia 404 (NoSuchElementException)
    // Chiamato da GET /api/cars/{id} e riutilizzato internamente da update, delete e averageRating
    public Car getById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Auto non trovata"));
    }

    // Crea una nuova auto delegando a fill() e salva su DB
    // Chiamato dall'endpoint POST /api/cars (solo ADMIN)
    public Car create(CarRequest request) {
        Car car = new Car();
        fill(car, request);
        return carRepository.save(car);
    }

    // Aggiorna un'auto esistente delegando a fill() e salva su DB
    // Chiamato dall'endpoint PUT /api/cars/{id} (solo ADMIN)
    public Car update(Long id, CarRequest request) {
        Car car = getById(id);
        fill(car, request);
        return carRepository.save(car);
    }

    // Elimina un'auto esistente dopo aver verificato che esista con getById()
    // Chiamato dall'endpoint DELETE /api/cars/{id} (solo ADMIN)
    public void delete(Long id) {
        carRepository.delete(getById(id));
    }

    // Calcola la media dei voti delle recensioni dell'auto (restituisce 0.0 se non ci sono recensioni)
    // Chiamato dall'endpoint GET /api/cars/{id}/average-rating
    public double averageRating(Long carId) {
        getById(carId);
        Double average = reviewRepository.averageRating(carId);
        return average == null ? 0.0 : average;
    }

    // Metodo privato di supporto (evita duplicazione tra create e update)
    private void fill(Car car, CarRequest request) {
        car.setModel(request.model());
        car.setYear(request.year());
        car.setBrand(brandRepository.findById(request.brandId())
                .orElseThrow(() -> new NoSuchElementException("Marca non trovata")));
        car.setCategory(categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NoSuchElementException("Categoria non trovata")));
        // Recupera il tipo di carburante dall'API esterna e lo imposta sull'oggetto Car
        car.setFuelType(apiNinjasClient.getFuelType(car.getBrand().getName(), car.getModel()));
    }
}