package com.autoreview.autoreview.repository;

import com.autoreview.autoreview.model.Car;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {

    @Query("SELECT c FROM Car c WHERE " +
           "(:brandId IS NULL OR c.brand.id = :brandId) AND " +
           "(:categoryId IS NULL OR c.category.id = :categoryId)")
    List<Car> filter(@Param("brandId") Long brandId,
                     @Param("categoryId") Long categoryId,
                     Sort sort);
}