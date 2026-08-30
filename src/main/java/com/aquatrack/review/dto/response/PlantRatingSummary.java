package com.aquatrack.review.dto.response;

public record PlantRatingSummary(
        Long plantId,
        Double averageRating, // null when the plant has zero reviews
        Long totalReviews
) {}