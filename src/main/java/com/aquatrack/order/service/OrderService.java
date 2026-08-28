package com.aquatrack.order.service;

import com.aquatrack.area.entity.Area;
import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.AccountStatus;
import com.aquatrack.common.enums.OrderStatus;
import com.aquatrack.common.enums.PaymentStatus;
import com.aquatrack.common.enums.PlantStatus;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.common.exception.ValidationException;
import com.aquatrack.order.dto.request.CreateOrderRequest;
import com.aquatrack.order.dto.request.UpdateOrderStatusRequest;
import com.aquatrack.order.dto.response.*;
import com.aquatrack.order.entity.Order;
import com.aquatrack.order.mapper.OrderMapper;
import com.aquatrack.order.repository.OrderRepository;
import com.aquatrack.plant.entity.AvailabilityArea;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.plant.repository.PlantRepository;
import com.aquatrack.user.entity.User;
import com.aquatrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final OrderMapper orderMapper;

    @Transactional
    public CustomerOrderDetails createOrder(CreateOrderRequest request) {
        Long customerId = currentUserProvider.getCurrentUserId();
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer Not Found"));

        Plant plant = plantRepository.getPlantByIdWithOwnerAndAreas(request.plantId())
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

        if (plant.getPlantOwner().getAccountStatus() != AccountStatus.ACTIVE
                || plant.getPlantStatus() != PlantStatus.ACTIVE) {
            throw new ResourceNotFoundException("Plant Not Found");
        }

        Area area = plant.getAvailabilityAreas().stream()
                .map(AvailabilityArea::getArea)
                .filter(a -> a.getId().equals(request.areaId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Selected Area Not Found"));

        Double pricePerCane = plant.getPricePerCane();
        double totalAmount = request.cans() * pricePerCane;

        Order order = Order.builder()
                .customer(customer)
                .plant(plant)
                .area(area)
                .deliveryAddress(request.deliveryAddress())
                .notes(request.notes())
                .cans(request.cans())
                .pricePerCane(pricePerCane)
                .totalAmount(totalAmount)
                .build();

        orderRepository.save(order);
        log.info("One-time order placed by customer {} for plant {}", customerId, plant.getPlantName());

        return orderMapper.toCustomerDetails(order);
    }

    @Transactional
    public void cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ValidationException("Only pending orders can be cancelled");
        }

        Long currentUserId = currentUserProvider.getCurrentUserId();
        boolean isCustomer = order.getCustomer().getId().equals(currentUserId);
        boolean isOwner = order.getPlant().getPlantOwner().getId().equals(currentUserId);
        if (!isCustomer && !isOwner) {
            throw new AccessDeniedException("You cannot access this resource");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Order {} cancelled", id);
    }

    @Transactional
    public void updateOrderStatus(Long id, UpdateOrderStatusRequest request) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Order order = orderRepository.findByIdAndPlant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ValidationException("Only pending orders can be updated");
        }
        if (request.status() == OrderStatus.PENDING) {
            throw new ValidationException("Cannot set order status back to pending");
        }

        order.setStatus(request.status());
        if (request.status() == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        orderRepository.save(order);
        log.info("Order {} status set to {}", id, request.status());
    }

    @Transactional
    public void markOrderPaid(Long id) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Order order = orderRepository.findByIdAndPlant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));

        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new ValidationException("Cannot mark payment before the order is delivered");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new ValidationException("Order is already marked paid");
        }

        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);
        log.info("Order {} marked paid", id);
    }

    @Transactional(readOnly = true)
    public CustomerOrderDetails getCustomerOrderDetails(Long id) {
        Long customerId = currentUserProvider.getCurrentUserId();
        Order order = orderRepository.findByIdAndCustomer_Id(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));
        return orderMapper.toCustomerDetails(order);
    }

    @Transactional(readOnly = true)
    public OwnerOrderDetails getOwnerOrderDetails(Long id) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Order order = orderRepository.findByIdAndPlant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));
        return orderMapper.toOwnerDetails(order);
    }

    @Transactional(readOnly = true)
    public AdminOrderDetails getAdminOrderDetails(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order Not Found"));
        return orderMapper.toAdminDetails(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerOrderDetails> getCustomerOrders(OrderStatus status, Pageable pageable) {
        Long customerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(orderRepository.customerOrderSummary(customerId, status, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<OwnerOrderDetails> getOwnerOrders(Long plantId, OrderStatus status,
                                                          PaymentStatus paymentStatus, String customerName,
                                                          Pageable pageable) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(orderRepository.ownerOrderSummary(
                plantId, ownerId, status, paymentStatus, customerName, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminOrderSummary> getAdminOrders(String plantName, String customerName,
                                                          OrderStatus status, PaymentStatus paymentStatus,
                                                          Pageable pageable) {
        return new PageResponse<>(orderRepository.adminOrderSummary(plantName, customerName, status, paymentStatus, pageable));
    }
}