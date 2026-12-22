package com.autoreview.autoreview.model;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ExpertUser extends User {
    private String specialization;
}