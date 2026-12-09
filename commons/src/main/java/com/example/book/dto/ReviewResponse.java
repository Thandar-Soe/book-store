package com.example.book.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Integer rating,
        String comment,
        String username,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
