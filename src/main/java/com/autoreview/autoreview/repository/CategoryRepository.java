package com.autoreview.autoreview.repository;

import com.autoreview.autoreview.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}