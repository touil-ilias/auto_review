package com.autoreview.autoreview.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Brand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    //Relazione unidirezionale (molti brand -> una nazione)
    @ManyToOne
    private Country country;
}