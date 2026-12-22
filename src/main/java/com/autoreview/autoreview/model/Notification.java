package com.autoreview.autoreview.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;
    //Stato di lettura (false = nuova, true = letta)
    private boolean seen;

    @ManyToOne
    private User user;
}