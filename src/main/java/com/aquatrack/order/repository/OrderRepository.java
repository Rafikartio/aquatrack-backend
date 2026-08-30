package com.aquatrack.order.repository;

import com.aquatrack.common.dto.PlantCountRow;
import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.PaymentStatus;
import com.aquatrack.order.dto.response.AdminOrderSummary;
import com.aquatrack.order.dto.response.CustomerOrderDetails;
import com.aquatrack.order.dto.response.OwnerOrderDetails;
import com.aquatrack.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndCustomer_Id(Long id, Long customerId);

    Optional<Order> findByIdAndPlant_PlantOwner_Id(Long id, Long ownerId);

    @Query("""
        SELECT new com.aquatrack.order.dto.response.CustomerOrderDetails(
            o.id, o.plant.plantName, o.plant.imageUrl, o.area.areaName, o.deliveryAddress,
            o.cans, o.pricePerCane, o.totalAmount, o.status, o.paymentStatus, o.createdAt, o.deliveredAt
        )
        FROM Order o
        WHERE o.customer.id = :customerId
        AND (:status IS NULL OR o.status = :status)
        ORDER BY o.createdAt DESC
    """)
    Page<CustomerOrderDetails> customerOrderSummary(
            @Param("customerId") Long customerId,
            @Param("status") OrderStatus status,
            Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.order.dto.response.OwnerOrderDetails(
            o.id, o.customer.username, o.customer.phone, o.area.areaName, o.deliveryAddress,
            o.notes, o.cans, o.pricePerCane, o.totalAmount, o.status, o.paymentStatus,
            o.createdAt, o.deliveredAt
        )
        FROM Order o
        WHERE o.plant.id = :plantId
        AND o.plant.plantOwner.id = :ownerId
        AND (:status IS NULL OR o.status = :status)
        AND (:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus)
        AND (:customerName IS NULL OR LOWER(o.customer.username) LIKE LOWER(CONCAT('%', :customerName, '%')))
        ORDER BY o.createdAt DESC
    """)
    Page<OwnerOrderDetails> ownerOrderSummary(
            @Param("plantId") Long plantId,
            @Param("ownerId") Long ownerId,
            @Param("status") OrderStatus status,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            @Param("customerName") String customerName,
            Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.order.dto.response.AdminOrderSummary(
            o.id, o.plant.plantName, o.customer.username, o.area.areaName,
            o.cans, o.totalAmount, o.status, o.paymentStatus, o.createdAt
        )
        FROM Order o
        WHERE (:plantName IS NULL OR LOWER(o.plant.plantName) LIKE LOWER(CONCAT('%', :plantName, '%')))
        AND (:customerName IS NULL OR LOWER(o.customer.username) LIKE LOWER(CONCAT('%', :customerName, '%')))
        AND (:status IS NULL OR o.status = :status)
        AND (:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus)
        ORDER BY o.createdAt DESC
    """)
    Page<AdminOrderSummary> adminOrderSummary(
            @Param("plantName") String plantName,
            @Param("customerName") String customerName,
            @Param("status") OrderStatus status,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            Pageable pageable);

    long countByStatus(OrderStatus status);

    long countByStatusAndPlant_PlantOwner_Id(OrderStatus status, Long ownerId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = 'DELIVERED'")
    double totalOrderRevenueAllTime();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o " +
            "WHERE o.plant.plantOwner.id = :ownerId AND o.status = 'DELIVERED'")
    double totalOrderRevenueForOwner(@Param("ownerId") Long ownerId);

    @Query("""
    SELECT new com.aquatrack.common.dto.PlantCountRow(o.plant.id, COUNT(o))
    FROM Order o
    WHERE o.plant.plantOwner.id = :ownerId AND o.status = 'PENDING'
    GROUP BY o.plant.id
""")
    List<PlantCountRow> countPendingOrdersGroupedByPlant(@Param("ownerId") Long ownerId);

    boolean existsByCustomer_IdAndPlant_IdAndStatus(Long customerId, Long plantId, OrderStatus status);
}