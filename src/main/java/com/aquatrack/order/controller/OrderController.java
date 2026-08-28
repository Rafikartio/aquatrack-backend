package com.aquatrack.order.controller;

import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.PaymentStatus;
import com.aquatrack.order.dto.request.CreateOrderRequest;
import com.aquatrack.order.dto.request.UpdateOrderStatusRequest;
import com.aquatrack.order.dto.response.*;
import com.aquatrack.order.service.OrderService;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerOrderDetails> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("Received request to place a one-time order");
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'PLANT_OWNER')")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        orderService.updateOrderStatus(id, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<Void> markOrderPaid(@PathVariable Long id) {
        orderService.markOrderPaid(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PageResponse<CustomerOrderDetails>> myOrders(
            @PageableDefault Pageable pageable, @RequestParam(required = false) OrderStatus status) {
        return ResponseEntity.ok(orderService.getCustomerOrders(status, pageable));
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerOrderDetails> myOrderDetails(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getCustomerOrderDetails(id));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<PageResponse<OwnerOrderDetails>> ownerOrders(
            @PageableDefault Pageable pageable,
            @RequestParam Long plantId,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String customerName) {
        return ResponseEntity.ok(orderService.getOwnerOrders(plantId, status, paymentStatus, customerName, pageable));
    }

    @GetMapping("/owner/{id}")
    @PreAuthorize("hasRole('PLANT_OWNER')")
    public ResponseEntity<OwnerOrderDetails> ownerOrderDetails(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOwnerOrderDetails(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<AdminOrderSummary>> adminOrders(
            @PageableDefault Pageable pageable,
            @RequestParam(required = false) String plantName,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) PaymentStatus paymentStatus) {
        return ResponseEntity.ok(orderService.getAdminOrders(plantName, customerName, status, paymentStatus, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminOrderDetails> adminOrderDetails(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getAdminOrderDetails(id));
    }
}