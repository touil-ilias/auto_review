package com.autoreview.autoreview.dto;

import jakarta.validation.constraints.NotBlank;

public record ProfileUpdateRequest(@NotBlank String nome, @NotBlank String cognome, String avatarUrl) {
}