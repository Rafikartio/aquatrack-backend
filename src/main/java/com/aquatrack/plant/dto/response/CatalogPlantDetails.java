package com.aquatrack.plant.dto.response;

import java.util.List;

public record CatalogPlantDetails(Long id,
                                  String plantName,
                                  String description,
                                  String imageUrl,
                                  Double pricePerCane,
                                  List<PlantArea> areas) {}
