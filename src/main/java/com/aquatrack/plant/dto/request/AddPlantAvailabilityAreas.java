package com.aquatrack.plant.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record AddPlantAvailabilityAreas(

        @NotNull(message = "Area Id Required")
        @Size(min = 1, message = "At least one area id")
        Set<Long> areaIdz) {}
