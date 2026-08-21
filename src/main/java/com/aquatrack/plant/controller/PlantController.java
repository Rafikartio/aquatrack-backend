package com.aquatrack.plant.controller;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.PlantStatus;
import com.aquatrack.plant.dto.request.CreatePlantRequest;
import com.aquatrack.plant.dto.request.UpdatePlantStatusRequest;
import com.aquatrack.plant.dto.response.*;
import com.aquatrack.plant.service.PlantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/plants")
@RequiredArgsConstructor
public class PlantController {

    private final PlantService plantService;

    @PreAuthorize("hasRole('PLANT_OWNER')")
    @PostMapping
    public ResponseEntity<PlantResponse> createPlant(
            @Valid @RequestBody CreatePlantRequest request) {

        log.info("Received request to create plant");
        PlantResponse response = plantService.createPlant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PageResponse<MyPlantSummary>> myPlantSummary(
            @PageableDefault Pageable pageable) {

        log.info("Received Request to get all plants for me");
        return ResponseEntity.ok(plantService.getMyPlantSummary(pageable));
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<MyPlantDetails> myPlantDetails(
            @PathVariable Long id) {

        log.info("Received Request to get plant details for me {}", id);
        return ResponseEntity.ok(plantService.getMyPlantDetails(id));
    }

    @PatchMapping("/{id}/image")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PlantResponse> uploadPlantImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        log.info("Received Request to upload plant image");
        return ResponseEntity.ok(plantService.uploadPlantImage(id, file));
    }

    @DeleteMapping("/{id}/image")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<Void> deletePlantImage(
            @PathVariable Long id) {

        log.info("Received Request to delete plant image");
        plantService.deletePlantImage(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<AdminPlantSummary>> adminPlantSummary(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) PlantStatus plantStatus) {

        log.info("Received Request to get all plants for admin");
        return ResponseEntity
                .ok(plantService.getAdminPlantSummary(plantStatus, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminPlantDetails> adminPlantDetails(
            @PathVariable Long id) {

        log.info("Received Request to get plant details for admin");
        return ResponseEntity.ok(plantService.getAdminPlantDetails(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updatePlantStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePlantStatusRequest request) {

        log.info("Received request to update plants status for id {}", id);
        plantService.updatePlantStatus(id, request);
        return ResponseEntity.noContent().build();
    }


}
