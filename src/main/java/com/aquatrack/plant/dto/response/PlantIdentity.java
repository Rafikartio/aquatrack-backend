package com.aquatrack.plant.dto.response;

import com.aquatrack.common.enums.PlantStatus;

public record PlantIdentity(Long id, String plantName, PlantStatus status) {}