package com.aquatrack.area.dto;

import java.time.LocalDateTime;

public record AreaResponse(Long id,
                           String areaName,
                           String city,
                           LocalDateTime createdAt) {}
