package com.autoreview.autoreview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CarRequest(@NotBlank String model, @NotNull Integer year,
                         @NotNull Long brandId, @NotNull Long categoryId) {
}