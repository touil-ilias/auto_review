package com.autoreview.autoreview.service;

import com.autoreview.autoreview.dto.ReviewRequest;
import com.autoreview.autoreview.dto.ReviewResponse;
import com.autoreview.autoreview.model.Notification;
import com.autoreview.autoreview.model.Review;
import com.autoreview.autoreview.repository.CarRepository;
import com.autoreview.autoreview.repository.NotificationRepository;
import com.autoreview.autoreview.repository.ReviewRepository;
import com.autoreview.autoreview.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final NotificationRepository notificationRepository;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository,
                         CarRepository carRepository, NotificationRepository notificationRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.notificationRepository = notificationRepository;
    }

    // Crea e salva una nuova recensione associandola all'utente loggato e all'auto specificata
    //Chiamato dall'endpoint POST /api/reviews
    public ReviewResponse create(ReviewRequest request, String email) {
        Review review = new Review();
        review.setContent(request.content());
        review.setRating(request.rating());
        review.setUser(userRepository.findByEmail(email).orElseThrow());
        review.setCar(carRepository.findById(request.carId())
                .orElseThrow(() -> new NoSuchElementException("Auto non trovata")));
        return toResponse(reviewRepository.save(review));
    }

    // Recupera tutte le recensioni di un'auto e le converte in una lista di DTO ReviewResponse
    // Chiamato dall'endpoint GET /api/cars/{carId}/reviews in ReviewController
    public List<ReviewResponse> getByCar(Long carId) {
        List<Review> reviews = reviewRepository.findByCarId(carId);
        List<ReviewResponse> result = new ArrayList<>();
        for (Review review : reviews) {
            result.add(toResponse(review));
        }
        return result;
    }

    // Operazione atomica: o riesce sia il salvataggio della review che della notifica, o fa rollback
    // Chiamato dall'endpoint PUT /api/reviews/{id}/verify (solo EXPERT o ADMIN)
    @Transactional
    public ReviewResponse verify(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Recensione non trovata"));
        review.setVerified(true);
        reviewRepository.save(review);

        // Genera automaticamente una notifica in-app per l'autore della recensione
        Notification notification = new Notification();
        notification.setUser(review.getUser());
        notification.setMessage("La tua recensione dell'auto " + review.getCar().getModel() + " è stata verificata");
        notificationRepository.save(notification);

        return toResponse(review);
    }


    private ReviewResponse toResponse(Review review) {
        // DTO di uscita: espone solo nome+cognome invece dell'intera entità User
        return new ReviewResponse(review.getId(), review.getContent(), review.getRating(),
                review.isVerified(),
                review.getUser().getNome() + " " + review.getUser().getCognome(),
                review.getCar().getId());
    }
}