package com.autoreview.autoreview.dto;

import java.time.LocalDate;

public record ProfileResponse(Long id, String nome, String cognome, String email,
                              String avatarUrl, LocalDate registrationDate, String role) {
}