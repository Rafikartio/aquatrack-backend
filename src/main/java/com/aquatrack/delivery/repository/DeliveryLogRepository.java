package com.aquatrack.delivery.repository;

import com.aquatrack.common.enums.DeliveryStatus;
import com.aquatrack.delivery.dto.response.CustomerDeliveryEntry;
import com.aquatrack.delivery.dto.response.OwnerDeliveryLogSummary;
import com.aquatrack.delivery.entity.DeliveryLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DeliveryLogRepository extends JpaRepository<DeliveryLog, Long> {

    Optional<DeliveryLog> findBySubscription_IdAndDeliveryDate(Long subscriptionId, LocalDate deliveryDate);

    boolean existsBySubscription_IdAndDeliveryDate(Long subscriptionId, LocalDate deliveryDate);

    Optional<DeliveryLog> findByIdAndSubscription_Plant_PlantOwner_Id(Long id, Long ownerId);

    List<DeliveryLog> findBySubscription_IdAndDeliveryDateBetweenOrderByDeliveryDateAsc(
            Long subscriptionId, LocalDate from, LocalDate to);

    @Query("""
        SELECT new com.aquatrack.delivery.dto.response.OwnerDeliveryLogSummary
        (dl.id, dl.subscription.id, dl.subscription.customer.username, dl.subscription.area.areaName,
        dl.deliveryDate, dl.deliveredCans, dl.status, dl.markedAt)
        FROM DeliveryLog dl
        WHERE dl.subscription.plant.id = :plantId
        AND dl.subscription.plant.plantOwner.id = :ownerId
        AND (:subscriptionId IS NULL OR dl.subscription.id = :subscriptionId)
        AND (:status IS NULL OR dl.status = :status)
        AND (:customerName IS NULL OR LOWER(dl.subscription.customer.username) LIKE LOWER(CONCAT('%', :customerName, '%')))
        AND (:from IS NULL OR dl.deliveryDate >= :from)
        AND (:to IS NULL OR dl.deliveryDate <= :to)
        ORDER BY dl.deliveryDate DESC
    """)
    Page<OwnerDeliveryLogSummary> ownerDeliveryLogSummary(
            @Param("plantId") Long plantId,
            @Param("ownerId") Long ownerId,
            @Param("subscriptionId") Long subscriptionId,
            @Param("status") DeliveryStatus status,
            @Param("customerName") String customerName,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.delivery.dto.response.CustomerDeliveryEntry
        (dl.id, dl.deliveryDate, dl.subscription.plant.plantName, dl.subscription.plant.imageUrl,
        dl.deliveredCans, dl.status)
        FROM DeliveryLog dl
        WHERE dl.subscription.id = :subscriptionId
        AND dl.subscription.customer.id = :customerId
        AND dl.deliveryDate BETWEEN :from AND :to
        ORDER BY dl.deliveryDate
    """)
    List<CustomerDeliveryEntry> customerDeliveryCalendar(
            @Param("subscriptionId") Long subscriptionId,
            @Param("customerId") Long customerId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}