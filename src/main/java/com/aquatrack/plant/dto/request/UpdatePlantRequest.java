package com.aquatrack.plant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdatePlantRequest(

        @NotBlank(message = "Plant Name Required")
        String plantName,

        String description,

        @NotNull(message = "Cane price Required")
        Double pricePerCane
) {}
