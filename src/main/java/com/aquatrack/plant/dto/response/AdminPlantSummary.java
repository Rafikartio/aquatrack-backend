package com.aquatrack.plant.dto.response;

import com.aquatrack.common.enums.PlantStatus;

import java.time.LocalDateTime;

public record AdminPlantSummary(Long id,
                                String plantName,
                                String imageUrl,
                                Long ownerId,
                                String ownerUsername,
                                PlantStatus plantStatus,
                                Double pricePeCane,
                                Long numberOfAreas,
                                LocalDateTime createdAt) {}
