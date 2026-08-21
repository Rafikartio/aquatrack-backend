package com.aquatrack.plant.dto.response;

import com.aquatrack.common.enums.AccountStatus;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PlantOwner(Long id,
                         String username,
                         String name,
                         String email,
                         String phone,
                         AccountStatus accountStatus) {}
