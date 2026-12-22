package com.autoreview.autoreview.repository;

import com.autoreview.autoreview.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByCarId(Long carId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.car.id = :carId")
    Double averageRating(@Param("carId") Long carId);
}