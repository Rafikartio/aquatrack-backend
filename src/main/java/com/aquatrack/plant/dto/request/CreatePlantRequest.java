package com.aquatrack.plant.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreatePlantRequest(
        @NotBlank(message = "Plant Name Required")
        String plantName,

        String description,

        @NotNull(message = "Areas Required")
        @Size(min = 1, message = "At least one Area should be selected")
        Set<Long> areaIdz,

        @NotNull(message = "Price Per Can Required")
        Double pricePerCane

) {}
