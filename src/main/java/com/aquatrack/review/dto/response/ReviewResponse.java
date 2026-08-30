package com.aquatrack.review.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long plantId,
        String plantName,
        String customerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}