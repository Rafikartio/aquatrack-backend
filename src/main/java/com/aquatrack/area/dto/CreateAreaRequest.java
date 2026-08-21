package com.aquatrack.area.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateAreaRequest(

        @NotBlank(message = "Area Name Required")
        String areaName,

        @NotBlank(message = "City Required")
        String city
) {}
