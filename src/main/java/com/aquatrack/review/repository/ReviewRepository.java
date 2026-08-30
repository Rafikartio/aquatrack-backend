package com.aquatrack.review.repository;

import com.aquatrack.review.dto.response.ReviewResponse;
import com.aquatrack.review.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByCustomer_IdAndPlant_Id(Long customerId, Long plantId);

    Optional<Review> findByIdAndCustomer_Id(Long id, Long customerId);

    @Query("""
        SELECT new com.aquatrack.review.dto.response.ReviewResponse(
            r.id, r.plant.id, r.plant.plantName, r.customer.username,
            r.rating, r.comment, r.createdAt, r.updatedAt
        )
        FROM Review r
        WHERE r.plant.id = :plantId
        ORDER BY r.createdAt DESC
    """)
    Page<ReviewResponse> findByPlantId(@Param("plantId") Long plantId, Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.review.dto.response.ReviewResponse(
            r.id, r.plant.id, r.plant.plantName, r.customer.username,
            r.rating, r.comment, r.createdAt, r.updatedAt
        )
        FROM Review r
        WHERE r.customer.id = :customerId
        ORDER BY r.createdAt DESC
    """)
    Page<ReviewResponse> findByCustomerId(@Param("customerId") Long customerId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.plant.id = :plantId")
    Double averageRatingForPlant(@Param("plantId") Long plantId);

    long countByPlant_Id(Long plantId);
}