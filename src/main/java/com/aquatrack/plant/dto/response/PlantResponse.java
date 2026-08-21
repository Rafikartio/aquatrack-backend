package com.aquatrack.plant.dto.response;

import com.aquatrack.common.enums.PlantStatus;

public record PlantResponse(Long id,
                            String plantName,
                            Double pricePerCane,
                            PlantStatus plantStatus) {}
