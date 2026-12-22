package com.autoreview.autoreview.repository;

import com.autoreview.autoreview.model.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {
}