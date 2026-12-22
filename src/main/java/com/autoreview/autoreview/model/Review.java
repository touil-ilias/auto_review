package com.autoreview.autoreview.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;
    private Integer rating;
    //true se scritta da un ExpertUser, false StandardUser
    private boolean verified; 

    @ManyToOne
    private User user;

    @ManyToOne
    private Car car;
}