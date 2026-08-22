package com.aquatrack.plant.dto.response;

public record CatalogPlantSummary(Long id,
                                  String plantName,
                                  String imageUrl,
                                  Double pricePerCane) {}
