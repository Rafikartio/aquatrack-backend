package com.aquatrack.subscription.repository;

import com.aquatrack.common.dto.PlantCountRow;
import com.aquatrack.common.enums.SubscriptionStatus;
import com.aquatrack.subscription.dto.response.AdminSubscriptionSummary;
import com.aquatrack.subscription.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    boolean existsByCustomerIdAndPlantIdAndStatus(Long customerId, Long plantId, SubscriptionStatus status);
    Page<Subscription> findByCustomerId(Long customerId, Pageable pageable);


    @Query("""
    SELECT s
    FROM Subscription s
    WHERE s.plant.id = :plantId
      AND s.plant.plantOwner.id = :ownerId
      AND (:status IS NULL OR s.status = :status)
      AND (:customerName IS NULL OR LOWER(s.customer.username) LIKE (CONCAT("%", :customerName, "%")))
""")
    Page<Subscription> findOwnerSubscriptions(
            @Param("plantId") Long plantId,
            @Param("ownerId") Long ownerId,
            @Param("status") SubscriptionStatus status,
            @Param("customerName") String customerName,
            Pageable pageable
    );


    @Query("""
    SELECT new com.aquatrack.subscription.dto.response.AdminSubscriptionSummary(
        s.id, c.id, c.name, p.id, p.plantName, p.imageUrl, s.cansPerDay, p.pricePerCane,
        a.areaName, s.status, s.startDate
    )
    FROM Subscription s
    JOIN s.customer c
    JOIN s.plant p
    JOIN s.area a
    WHERE (:plantName IS NULL OR LOWER(p.plantName) LIKE LOWER(CONCAT('%', :plantName, '%')))
      AND (:customerName IS NULL OR LOWER(c.username) LIKE LOWER(CONCAT('%', :customerName, '%')))
      AND (:status IS NULL OR s.status = :status)
""")
    Page<AdminSubscriptionSummary> adminSubscriptionSummary(
            @Param("plantName") String plantName,
            @Param("customerName") String customerName,
            @Param("status") SubscriptionStatus status,
            Pageable pageable
    );

    long countByStatus(SubscriptionStatus status);

    @Query("""
    SELECT new com.aquatrack.common.dto.PlantCountRow(s.plant.id, COUNT(s))
    FROM Subscription s
    WHERE s.plant.plantOwner.id = :ownerId AND s.status = 'ACTIVE'
    GROUP BY s.plant.id
""")
    List<PlantCountRow> countActiveSubscriptionsGroupedByPlant(@Param("ownerId") Long ownerId);

    boolean existsByCustomer_IdAndPlant_Id(Long customerId, Long plantId);
}
