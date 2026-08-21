package com.aquatrack.plant.dto.response;

import com.aquatrack.common.enums.PlantStatus;

import java.time.LocalDateTime;

public record MyPlantSummary(Long id,
                             String plantName,
                             String imageUrl,
                             PlantStatus plantStatus,
                             Double pricePerCane,
                             Long numberOfAreas,
                             LocalDateTime createdAt) {}
