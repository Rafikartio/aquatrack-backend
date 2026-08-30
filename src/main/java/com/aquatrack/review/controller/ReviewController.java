package com.aquatrack.review.controller;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.review.dto.request.CreateReviewRequest;
import com.aquatrack.review.dto.request.UpdateReviewRequest;
import com.aquatrack.review.dto.response.PlantRatingSummary;
import com.aquatrack.review.dto.response.ReviewResponse;
import com.aquatrack.review.service.ReviewService;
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
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody CreateReviewRequest request) {
        log.info("Received request to create a review");
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.createReview(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable Long id, @Valid @RequestBody UpdateReviewRequest request) {
        return ResponseEntity.ok(reviewService.updateReview(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/plant/{plantId}")
    public ResponseEntity<PageResponse<ReviewResponse>> plantReviews(
            @PathVariable Long plantId, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(reviewService.getPlantReviews(plantId, pageable));
    }

    @GetMapping("/plant/{plantId}/summary")
    public ResponseEntity<PlantRatingSummary> plantRatingSummary(@PathVariable Long plantId) {
        return ResponseEntity.ok(reviewService.getPlantRatingSummary(plantId));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PageResponse<ReviewResponse>> myReviews(@PageableDefault Pageable pageable) {
        return ResponseEntity.ok(reviewService.getMyReviews(pageable));
    }
}