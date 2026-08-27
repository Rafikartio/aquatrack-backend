package com.aquatrack.delivery.service;

import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.DeliveryStatus;
import com.aquatrack.common.enums.SubscriptionStatus;
import com.aquatrack.common.exception.DuplicateResourceException;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.common.exception.ValidationException;
import com.aquatrack.delivery.dto.request.CreateDeliveryLogRequest;
import com.aquatrack.delivery.dto.request.MarkDeliveryRequest;
import com.aquatrack.delivery.dto.response.*;
import com.aquatrack.delivery.entity.DeliveryLog;
import com.aquatrack.delivery.repository.DeliveryLogRepository;
import com.aquatrack.subscription.entity.Subscription;
import com.aquatrack.subscription.repository.SubscriptionRepository;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.plant.repository.PlantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryLogService {

    private final DeliveryLogRepository deliveryLogRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PlantRepository plantRepository;
    private final CurrentUserProvider currentUserProvider;

    /** Powers the "mark a delivery" screen. Tells the frontend whether to
     * POST (create) or PATCH an existing log (edit), and what to pre-fill. */
    @Transactional(readOnly = true)
    public DeliveryMarkPrefillResponse getMarkPrefill(Long subscriptionId, LocalDate date) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription Not Found"));

        if (!subscription.getPlant().getPlantOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You do not own this plant");
        }

        DeliveryLog existing = deliveryLogRepository
                .findBySubscription_IdAndDeliveryDate(subscriptionId, date)
                .orElse(null);

        return new DeliveryMarkPrefillResponse(
                subscription.getId(),
                existing != null ? existing.getId() : null,
                subscription.getPlant().getPlantName(),
                subscription.getCustomer().getUsername(),
                subscription.getArea().getAreaName(),
                subscription.getDeliveryAddress(),
                date,
                subscription.getCansPerDay(),
                existing != null ? existing.getDeliveredCans() : null,
                existing != null ? existing.getStatus() : null
        );
    }

    @Transactional
    public OwnerDeliveryLogSummary createDeliveryLog(CreateDeliveryLogRequest request) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Subscription subscription = subscriptionRepository.findById(request.subscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription Not Found"));

        if (!subscription.getPlant().getPlantOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You do not own this plant");
        }

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ValidationException("Cannot log a delivery for an inactive subscription");
        }

        boolean alreadyLogged = deliveryLogRepository.existsBySubscription_IdAndDeliveryDate(
                request.subscriptionId(), request.deliveryDate());
        if (alreadyLogged) {
            throw new DuplicateResourceException(
                    "Delivery already logged for this date — edit the existing log instead");
        }

        DeliveryLog deliveryLog = DeliveryLog.builder()
                .subscription(subscription)
                .deliveryDate(request.deliveryDate())
                .deliveredCans(request.deliveredCans())
                .status(request.status())
                .build();

        deliveryLogRepository.save(deliveryLog);
        log.info("Delivery logged for subscription {} on {}", subscription.getId(), request.deliveryDate());

        return new OwnerDeliveryLogSummary(
                deliveryLog.getId(),
                subscription.getId(),
                subscription.getCustomer().getUsername(),
                subscription.getArea().getAreaName(),
                deliveryLog.getDeliveryDate(),
                deliveryLog.getDeliveredCans(),
                deliveryLog.getStatus(),
                deliveryLog.getMarkedAt()
        );
    }

    @Transactional
    public OwnerDeliveryLogSummary updateDeliveryLog(Long id, MarkDeliveryRequest request) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        DeliveryLog deliveryLog = deliveryLogRepository
                .findByIdAndSubscription_Plant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Delivery Log Not Found"));

        deliveryLog.setDeliveredCans(request.deliveredCans());
        deliveryLog.setStatus(request.status());
        deliveryLogRepository.save(deliveryLog);

        log.info("Delivery log {} updated to status {}", id, request.status());

        Subscription subscription = deliveryLog.getSubscription();
        return new OwnerDeliveryLogSummary(
                deliveryLog.getId(),
                subscription.getId(),
                subscription.getCustomer().getUsername(),
                subscription.getArea().getAreaName(),
                deliveryLog.getDeliveryDate(),
                deliveryLog.getDeliveredCans(),
                deliveryLog.getStatus(),
                deliveryLog.getMarkedAt()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<OwnerDeliveryLogSummary> getOwnerDeliveryLogs(
            Long plantId,
            Long subscriptionId,
            DeliveryStatus status,
            String customerName,
            LocalDate from,
            LocalDate to,
            Pageable pageable) {

        Long ownerId = currentUserProvider.getCurrentUserId();

        Plant plant = plantRepository.findByPlantOwnerIdAndId(ownerId, plantId) // fixed order
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

        return new PageResponse<>(deliveryLogRepository.ownerDeliveryLogSummary(
                plant.getId(), ownerId, subscriptionId, status, customerName, from, to, pageable));
    }

    @Transactional(readOnly = true)
    public CustomerDeliveryCalendarResponse getCustomerCalendar(Long subscriptionId, int year, int month) {
        Long customerId = currentUserProvider.getCurrentUserId();

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription Not Found"));

        if (!subscription.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedException("You do not own this subscription");
        }

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ValidationException("Calendar is only available for active subscriptions");
        }

        YearMonth ym = YearMonth.of(year, month);
        List<CustomerDeliveryEntry> rows = deliveryLogRepository.customerDeliveryCalendar(
                subscriptionId, customerId, ym.atDay(1), ym.atEndOfMonth());

        Map<LocalDate, List<CustomerDeliveryEntry>> byDate = new HashMap<>();
        for (CustomerDeliveryEntry row : rows) {
            byDate.computeIfAbsent(row.deliveryDate(), d -> new ArrayList<>()).add(row);
        }

        List<CustomerDeliveryCalendarDay> days = new ArrayList<>();
        for (int d = 1; d <= ym.lengthOfMonth(); d++) {
            LocalDate date = ym.atDay(d);
            days.add(new CustomerDeliveryCalendarDay(date, byDate.getOrDefault(date, List.of())));
        }

        return new CustomerDeliveryCalendarResponse(year, month, days);
    }
}