package com.aquatrack.review.service;

import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.UserRole;
import com.aquatrack.common.exception.DuplicateResourceException;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.common.exception.ValidationException;
import com.aquatrack.order.repository.OrderRepository;
import com.aquatrack.subscription.repository.SubscriptionRepository;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.plant.repository.PlantRepository;
import com.aquatrack.review.dto.request.CreateReviewRequest;
import com.aquatrack.review.dto.request.UpdateReviewRequest;
import com.aquatrack.review.dto.response.PlantRatingSummary;
import com.aquatrack.review.dto.response.ReviewResponse;
import com.aquatrack.review.entity.Review;
import com.aquatrack.review.repository.ReviewRepository;
import com.aquatrack.user.entity.User;
import com.aquatrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final OrderRepository orderRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public ReviewResponse createReview(CreateReviewRequest request) {
        Long customerId = currentUserProvider.getCurrentUserId();
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer Not Found"));

        Plant plant = plantRepository.findById(request.plantId())
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

        validateEligibility(customerId, plant.getId());

        if (reviewRepository.existsByCustomer_IdAndPlant_Id(customerId, plant.getId())) {
            throw new DuplicateResourceException(
                    "You've already reviewed this plant — edit your existing review instead");
        }

        Review review = Review.builder()
                .customer(customer)
                .plant(plant)
                .rating(request.rating())
                .comment(request.comment())
                .build();

        reviewRepository.save(review);
        log.info("Review created by customer {} for plant {}", customerId, plant.getPlantName());

        return toResponse(review);
    }

    @Transactional
    public ReviewResponse updateReview(Long id, UpdateReviewRequest request) {
        Long customerId = currentUserProvider.getCurrentUserId();
        Review review = reviewRepository.findByIdAndCustomer_Id(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Review Not Found"));

        review.setRating(request.rating());
        review.setComment(request.comment());
        reviewRepository.save(review);
        log.info("Review {} updated by customer {}", id, customerId);

        return toResponse(review);
    }

    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review Not Found"));

        boolean isOwner = currentUserProvider.isPlantOwner();
        boolean isAdmin = currentUserProvider.isAdmin();

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You cannot delete this review");
        }

        reviewRepository.delete(review);
        log.info("Review {} deleted by user {}", id, currentUserProvider.getCurrentUserId());
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getPlantReviews(Long plantId, Pageable pageable) {
        return new PageResponse<>(reviewRepository.findByPlantId(plantId, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getMyReviews(Pageable pageable) {
        Long customerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(reviewRepository.findByCustomerId(customerId, pageable));
    }

    @Transactional(readOnly = true)
    public PlantRatingSummary getPlantRatingSummary(Long plantId) {
        Double average = reviewRepository.averageRatingForPlant(plantId);
        long total = reviewRepository.countByPlant_Id(plantId);
        return new PlantRatingSummary(plantId, average, total);
    }

    private void validateEligibility(Long customerId, Long plantId) {
        boolean hasSubscribed = subscriptionRepository.existsByCustomer_IdAndPlant_Id(customerId, plantId);
        boolean hasCompletedOrder = orderRepository
                .existsByCustomer_IdAndPlant_IdAndStatus(customerId, plantId, OrderStatus.DELIVERED);

        if (!hasSubscribed && !hasCompletedOrder) {
            throw new ValidationException(
                    "You can only review a plant you've subscribed to or received a delivered order from");
        }
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getPlant().getId(),
                review.getPlant().getPlantName(),
                review.getCustomer().getUsername(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}