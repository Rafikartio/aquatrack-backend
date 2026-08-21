package com.aquatrack.plant.dto.request;

import com.aquatrack.common.enums.PlantStatus;
import jakarta.validation.constraints.NotNull;

public record UpdatePlantStatusRequest(
        @NotNull PlantStatus plantStatus
        ) {}
