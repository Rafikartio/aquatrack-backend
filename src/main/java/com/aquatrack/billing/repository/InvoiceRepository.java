package com.aquatrack.billing.repository;

import com.aquatrack.billing.dto.response.InvoiceSummary;
import com.aquatrack.billing.entity.Invoice;
import com.aquatrack.common.enums.InvoiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findTopBySubscription_IdOrderByPeriodEndDesc(Long subscriptionId);
    List<Invoice> findBySubscription_IdOrderByPeriodStartAsc(Long subscriptionId);

    @Query("""
    SELECT i FROM Invoice i
    JOIN FETCH i.subscription s
    JOIN FETCH s.plant p
    JOIN FETCH p.plantOwner
    JOIN FETCH s.customer c
    JOIN FETCH s.area a
    LEFT JOIN FETCH i.lineItems
    WHERE i.id = :id
""")
    Optional<Invoice> getByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT new com.aquatrack.billing.dto.response.InvoiceSummary
        (i.id, CONCAT('INV-', CAST(i.id AS string)), i.subscription.id, i.subscription.plant.plantName,
        i.subscription.customer.username, i.periodStart, i.periodEnd, i.totalCans, i.totalAmount,
        i.status, i.issuedAt)
        FROM Invoice i
        WHERE i.subscription.customer.id = :customerId
        AND (:status IS NULL OR i.status = :status)
        ORDER BY i.issuedAt DESC
    """)
    Page<InvoiceSummary> customerInvoiceSummary(
            @Param("customerId") Long customerId,
            @Param("status") InvoiceStatus status,
            Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.billing.dto.response.InvoiceSummary
        (i.id, CONCAT('INV-', CAST(i.id AS string)), i.subscription.id, i.subscription.plant.plantName,
        i.subscription.customer.username, i.periodStart, i.periodEnd, i.totalCans, i.totalAmount,
        i.status, i.issuedAt)
        FROM Invoice i
        WHERE i.subscription.plant.id = :plantId
        AND i.subscription.plant.plantOwner.id = :ownerId
        AND (:subscriptionId IS NULL OR i.subscription.id = :subscriptionId)
        AND (:status IS NULL OR i.status = :status)
        AND (:customerName IS NULL OR LOWER(i.subscription.customer.username) LIKE LOWER(CONCAT('%', :customerName, '%')))
        ORDER BY i.issuedAt DESC
    """)
    Page<InvoiceSummary> ownerInvoiceSummary(
            @Param("plantId") Long plantId,
            @Param("ownerId") Long ownerId,
            @Param("subscriptionId") Long subscriptionId,
            @Param("status") InvoiceStatus status,
            @Param("customerName") String customerName,
            Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.billing.dto.response.InvoiceSummary
        (i.id, CONCAT('INV-', CAST(i.id AS string)), i.subscription.id, i.subscription.plant.plantName,
        i.subscription.customer.username, i.periodStart, i.periodEnd, i.totalCans, i.totalAmount,
        i.status, i.issuedAt)
        FROM Invoice i
        WHERE (:plantName IS NULL OR LOWER(i.subscription.plant.plantName) LIKE LOWER(CONCAT('%', :plantName, '%')))
        AND (:customerName IS NULL OR LOWER(i.subscription.customer.username) LIKE LOWER(CONCAT('%', :customerName, '%')))
        AND (:status IS NULL OR i.status = :status)
        ORDER BY i.issuedAt DESC
    """)
    Page<InvoiceSummary> adminInvoiceSummary(
            @Param("plantName") String plantName,
            @Param("customerName") String customerName,
            @Param("status") InvoiceStatus status,
            Pageable pageable);

    Optional<Invoice> findByIdAndSubscription_Plant_PlantOwner_Id(Long id, Long ownerId);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i")
    double totalInvoicedAmountAllTime();

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.status = 'PAID'")
    double totalCollectedAllTime();

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.status = 'UNPAID'")
    double totalOutstandingAllTime();

    long countByStatus(InvoiceStatus status);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.subscription.plant.plantOwner.id = :ownerId")
    double totalInvoicedAmountForOwner(@Param("ownerId") Long ownerId);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i " +
            "WHERE i.subscription.plant.plantOwner.id = :ownerId AND i.status = 'UNPAID'")
    double totalOutstandingForOwner(@Param("ownerId") Long ownerId);

    @Query("SELECT COUNT(i) FROM Invoice i " +
            "WHERE i.subscription.plant.plantOwner.id = :ownerId AND i.status = 'UNPAID'")
    long countUnpaidForOwner(@Param("ownerId") Long ownerId);
}