package com.autoreview.autoreview.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String model;
    private Integer year;
    private String fuelType;

    @ManyToOne
    private Brand brand;

    @ManyToOne
    private Category category;
}