package com.autoreview.autoreview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BrandRequest(@NotBlank String name, @NotNull Long countryId) {
}