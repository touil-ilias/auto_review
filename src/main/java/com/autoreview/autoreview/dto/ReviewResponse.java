package com.autoreview.autoreview.dto;

public record ReviewResponse(Long id, String content, Integer rating,
                             boolean verified, String author, Long carId) {
}