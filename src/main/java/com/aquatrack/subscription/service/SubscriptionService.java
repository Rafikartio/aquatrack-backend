package com.aquatrack.subscription.service;

import com.aquatrack.area.entity.Area;
import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.AccountStatus;
import com.aquatrack.common.enums.PlantStatus;
import com.aquatrack.common.enums.SubscriptionStatus;
import com.aquatrack.common.exception.DuplicateResourceException;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.subscription.dto.request.CreateSubscriptionRequest;
import com.aquatrack.subscription.dto.response.AdminSubscriptionDetails;
import com.aquatrack.subscription.dto.response.AdminSubscriptionSummary;
import com.aquatrack.subscription.dto.response.CustomerSubscriptionDetails;
import com.aquatrack.subscription.dto.response.OwnerSubscriptionDetails;
import com.aquatrack.subscription.entity.Subscription;
import com.aquatrack.subscription.mapper.SubscriptionMapper;
import com.aquatrack.subscription.repository.SubscriptionRepository;
import com.aquatrack.plant.entity.AvailabilityArea;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.plant.repository.PlantRepository;
import com.aquatrack.user.entity.User;
import com.aquatrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;


@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final SubscriptionMapper subscriptionMapper;

    @Transactional
    public CustomerSubscriptionDetails createSubscription(CreateSubscriptionRequest request) {
        Long customerId = currentUserProvider.getCurrentUserId();
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Plant plant = plantRepository.getPlantByIdWithOwnerAndAreas(request.plantId())
                .orElseThrow(()-> new ResourceNotFoundException("Plant Not Found"));

       validateSubscription(plant, customer);
       Area area = getArea(plant, request.areaId());

        Subscription subscription = Subscription.builder()
                .plant(plant)
                .customer(customer)
                .area(area)
                .deliveryAddress(request.deliveryAddress())
                .cansPerDay(request.cansPerDay())
                .build();

        subscriptionRepository.save(subscription);
        log.info("Subscription Created for customer {} in plant {}",
                customer.getId(), plant.getPlantName());

        return subscriptionMapper.toCustomerDetails(subscription);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerSubscriptionDetails> getCustomerSubscriptions(Pageable pageable) {
        Page<CustomerSubscriptionDetails> subscriptions = subscriptionRepository
                .findByCustomerId(currentUserProvider.getCurrentUserId(),pageable)
                .map(subscriptionMapper::toCustomerDetails);

        return new PageResponse<>(subscriptions);
    }

    @Transactional(readOnly = true)
    public PageResponse<OwnerSubscriptionDetails> getOwnerSubscriptions(Long plantId,
                                                                        SubscriptionStatus status,
                                                                        String customerName,
                                                                        Pageable pageable) {

        Long ownerId = currentUserProvider.getCurrentUserId();
        Page<OwnerSubscriptionDetails> subscriptions = subscriptionRepository
                .findOwnerSubscriptions(
                      plantId, ownerId,  status, customerName, pageable)
                .map(subscriptionMapper::toOwnerDetails);

        return new PageResponse<>(subscriptions);

    }

    @Transactional
    public void cancelSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        validateCancelSubscription(subscription);


        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setEndDate(LocalDate.now());
        subscriptionRepository.save(subscription);
        log.info("Subscription cancelled successfully");

    }

    @Transactional(readOnly = true)
    public PageResponse<AdminSubscriptionSummary> getAdminSubscriptionSummary(String plantName,
                                                                           String customerName,
                                                                           SubscriptionStatus status,
                                                                           Pageable pageable) {
        Page<AdminSubscriptionSummary> subscriptions = subscriptionRepository
                .adminSubscriptionSummary(plantName, customerName, status, pageable);

        return new PageResponse<>(subscriptions);
    }

    @Transactional(readOnly = true)
    public AdminSubscriptionDetails getAdminSubscriptionDetails(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        return subscriptionMapper.toAdminDetails(subscription);
    }

    private Area getArea(Plant plant, Long areaId) {

        log.info("Requested areaId: {}", areaId);

        plant.getAvailabilityAreas().forEach(aa ->
                log.info(
                        "Available area: availabilityAreaId={}, areaId={}, areaName={}",
                        aa.getId(),
                        aa.getArea().getId(),
                        aa.getArea().getAreaName()
                )
        );

        return plant.getAvailabilityAreas().stream()
                .map(AvailabilityArea::getArea)
                .filter(area -> area.getId().equals(areaId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException("Selected Area Not Found"));
    }

    private void validateSubscription(Plant plant, User customer) {

        if(plant.getPlantOwner().getAccountStatus() != AccountStatus.ACTIVE
        || plant.getPlantStatus() != PlantStatus.ACTIVE) {
            throw new ResourceNotFoundException("Plant Not Found");
        }

        boolean isExist = subscriptionRepository.existsByCustomerIdAndPlantIdAndStatus
                (customer.getId(), plant.getId(), SubscriptionStatus.ACTIVE);

        if(isExist) {
            throw new DuplicateResourceException("Subscription already exists");
        }
    }

    private void validateCancelSubscription(Subscription subscription) {
        if(subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new ResourceNotFoundException("Subscription Not Found");
        }

        Long currentUserId = currentUserProvider.getCurrentUserId();
        boolean isCustomer = subscription.getCustomer().getId().equals(currentUserId);
        boolean isOwner = subscription.getPlant().getPlantOwner().getId().equals(currentUserId);
        if(!isCustomer && !isOwner) {
            throw new AccessDeniedException("You cannot access this Resource");
        }
    }
}
