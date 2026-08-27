package com.aquatrack.delivery.controller;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.DeliveryStatus;
import com.aquatrack.delivery.dto.request.CreateDeliveryLogRequest;
import com.aquatrack.delivery.dto.request.MarkDeliveryRequest;
import com.aquatrack.delivery.dto.response.*;
import com.aquatrack.delivery.service.DeliveryLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryLogController {

    private final DeliveryLogService deliveryLogService;

    @GetMapping("/mark-prefill/{subscriptionId}/{date}")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<DeliveryMarkPrefillResponse> markPrefill(
            @PathVariable Long subscriptionId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        log.info("Received request to prefill delivery mark for subscription {}", subscriptionId);
        return ResponseEntity.ok(deliveryLogService.getMarkPrefill(subscriptionId, date));
    }

    @PostMapping
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<OwnerDeliveryLogSummary> createDeliveryLog(
            @Valid @RequestBody CreateDeliveryLogRequest request) {

        log.info("Received request to log a delivery");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryLogService.createDeliveryLog(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<OwnerDeliveryLogSummary> updateDeliveryLog(
            @PathVariable Long id,
            @Valid @RequestBody MarkDeliveryRequest request) {

        log.info("Received request to update delivery log {}", id);
        return ResponseEntity.ok(deliveryLogService.updateDeliveryLog(id, request));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PageResponse<OwnerDeliveryLogSummary>> ownerDeliveryLogs(
            @PageableDefault Pageable pageable,
            @RequestParam Long plantId,
            @RequestParam(required = false) Long subscriptionId,
            @RequestParam(required = false) DeliveryStatus status,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        log.info("Received request to get delivery logs for plant {}", plantId);
        return ResponseEntity.ok(deliveryLogService.getOwnerDeliveryLogs(
                plantId, subscriptionId, status, customerName, from, to, pageable));
    }

    @GetMapping("/me/calendar")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerDeliveryCalendarResponse> myCalendar(
            @RequestParam Long subscriptionId,
            @RequestParam int year,
            @RequestParam int month) {

        log.info("Customer delivery calendar request for subscription {} {}-{}", subscriptionId, year, month);
        return ResponseEntity.ok(deliveryLogService.getCustomerCalendar(subscriptionId, year, month));
    }
}