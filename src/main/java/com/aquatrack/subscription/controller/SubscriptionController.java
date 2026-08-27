package com.aquatrack.subscription.controller;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.SubscriptionStatus;
import com.aquatrack.subscription.dto.request.CreateSubscriptionRequest;
import com.aquatrack.subscription.dto.response.AdminSubscriptionDetails;
import com.aquatrack.subscription.dto.response.AdminSubscriptionSummary;
import com.aquatrack.subscription.dto.response.CustomerSubscriptionDetails;
import com.aquatrack.subscription.dto.response.OwnerSubscriptionDetails;
import com.aquatrack.subscription.service.SubscriptionService;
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
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerSubscriptionDetails> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request) {

        log.info("Received request to create a subscription");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.createSubscription(request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PageResponse<CustomerSubscriptionDetails>> customerSubscriptions(
            @PageableDefault Pageable pageable) {

        log.info("Received request to get all my subscriptions");
        return ResponseEntity.ok(subscriptionService.getCustomerSubscriptions(pageable));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PageResponse<OwnerSubscriptionDetails>> ownerSubscriptionDetails(
            @PageableDefault Pageable pageable,
            @RequestParam Long plantId,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) SubscriptionStatus status) {

        log.info("Received request to get all subscriptions");
        return ResponseEntity.ok(subscriptionService.getOwnerSubscriptions(
                plantId, status, customerName, pageable));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<AdminSubscriptionSummary>> adminSubscriptionSummary(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) String plantName,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) SubscriptionStatus status) {

        log.info("Received request to get all subscriptions summary for admin");
        return ResponseEntity.ok(subscriptionService
                .getAdminSubscriptionSummary(plantName, customerName, status, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminSubscriptionDetails> adminSubscriptionDetails(
            @PathVariable Long id) {

        log.info("Received request to get  subscription Details for admin");
        return ResponseEntity.ok(subscriptionService.getAdminSubscriptionDetails(id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('PLANT_OWNER', 'CUSTOMER')")
    public ResponseEntity<Void> cancelSubscription(
            @PathVariable Long id) {

        log.info("Received request to cancel subscription");
        subscriptionService.cancelSubscription(id);
        return ResponseEntity.noContent().build();
    }

}
