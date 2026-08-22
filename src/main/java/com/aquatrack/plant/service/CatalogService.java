package com.aquatrack.plant.service;

import com.aquatrack.common.enums.AccountStatus;
import com.aquatrack.plant.dto.response.CatalogPlantDetails;
import com.aquatrack.plant.dto.response.CatalogPlantSummary;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.plant.mapper.PlantMapper;
import com.aquatrack.plant.repository.PlantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final PlantRepository plantRepository;
    private final PlantMapper plantMapper;

    @Transactional(readOnly = true)
    public PageResponse<CatalogPlantSummary> catalogPlantSummary(
            Pageable pageable,
            String plantName,
            String areaName,
            String city) {

        return new PageResponse<>
                (plantRepository.catalogPlantSummary(plantName, areaName, city, pageable));
    }

    @Transactional(readOnly = true)
    public CatalogPlantDetails  getCatalogPlantDetails(Long id) {
        Plant plant = plantRepository.getCatalogPlantByIdWIthArea(id)
                .orElseThrow(()-> new ResourceNotFoundException("Plant not found"));
        return plantMapper.toCatalogPlantDetails(plant);
    }
}
