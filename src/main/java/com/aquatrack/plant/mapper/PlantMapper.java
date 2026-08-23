package com.aquatrack.plant.mapper;

import com.aquatrack.plant.dto.request.CreatePlantRequest;
import com.aquatrack.plant.dto.request.UpdatePlantRequest;
import com.aquatrack.plant.dto.response.*;
import com.aquatrack.plant.entity.AvailabilityArea;
import com.aquatrack.plant.entity.Plant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PlantMapper {

    Plant toEntity(CreatePlantRequest request);

    PlantResponse toResponse(Plant plant);
    void updatePlantFromUpdatePlantRequest(UpdatePlantRequest request, @MappingTarget Plant plant);

    @Mapping(source = "availabilityAreas", target = "areas")
    AdminPlantDetails toAdminPlantDetails(Plant plant);

    @Mapping(source = "availabilityAreas", target = "areas")
    MyPlantDetails toMyPlantDetails(Plant plant);

    @Mapping(source = "availabilityAreas", target = "areas")
    CatalogPlantDetails toCatalogPlantDetails(Plant plant);

    @Mapping(source = "area.id", target = "id")
    @Mapping(source = "area.areaName", target = "areaName")
    @Mapping(source = "area.city", target = "city")
    PlantArea toPlantArea(AvailabilityArea availabilityArea);
}