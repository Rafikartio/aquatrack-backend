package com.aquatrack.area.controller;

import com.aquatrack.area.dto.AreaResponse;
import com.aquatrack.area.dto.CreateAreaRequest;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.area.service.AreaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/areas")
@RequiredArgsConstructor
public class AreaController {

    private final AreaService areaService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AreaResponse> createArea(
            @Valid @RequestBody CreateAreaRequest request) {

        log.info("Received request to create area : {}", request.areaName());
        AreaResponse response = areaService.createArea(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANT_OWNER')")
    public ResponseEntity<PageResponse<AreaResponse>> allAreas(
            @PageableDefault Pageable pageable) {

        log.info("Received request to get all areas");
        return ResponseEntity.ok(areaService.getAllAreas(pageable));
    }
}
