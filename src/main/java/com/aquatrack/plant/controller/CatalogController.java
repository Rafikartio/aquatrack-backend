package com.aquatrack.plant.controller;

import com.aquatrack.order.service.OrderService;
import com.aquatrack.plant.dto.response.CatalogPlantDetails;
import com.aquatrack.plant.dto.response.CatalogPlantSummary;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.plant.service.CatalogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;
    private final OrderService orderService;

    @GetMapping("/plants")
    public ResponseEntity<PageResponse<CatalogPlantSummary>> catalogPlantSummary(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) String plantName,
            @RequestParam(required = false) String areaName,
            @RequestParam(required = false) String city) {

        log.info("Catalog Plant Summary Request");
        return ResponseEntity.ok(catalogService.catalogPlantSummary(pageable, plantName, areaName, city));

    }

    @GetMapping("/plants/{id}")
    public ResponseEntity<CatalogPlantDetails>  catalogPlantDetails(
            @PathVariable Long id) {

        log.info("Catalog Plant Details Request");
        CatalogPlantDetails plantDetails = catalogService.getCatalogPlantDetails(id);
        CatalogPlantDetails response = new CatalogPlantDetails(plantDetails.id(),
                plantDetails.plantName(), plantDetails.description(), plantDetails.description(),
                plantDetails.pricePerCane(), plantDetails.areas());
        return ResponseEntity.ok(catalogService.getCatalogPlantDetails(id));
    }
}
