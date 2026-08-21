package com.aquatrack.plant.dto.response;

import com.aquatrack.common.enums.PlantStatus;

import java.time.LocalDateTime;
import java.util.List;

public record MyPlantDetails(Long id,
                             String plantName,
                             String description,
                             String imageUrl,
                             Double pricePerCane,
                             PlantStatus plantStatus,
                             LocalDateTime createdAt,
                             List<PlantArea> areas) {}
