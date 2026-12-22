package com.autoreview.autoreview.repository;

import com.autoreview.autoreview.model.Country;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountryRepository extends JpaRepository<Country, Long> {
}