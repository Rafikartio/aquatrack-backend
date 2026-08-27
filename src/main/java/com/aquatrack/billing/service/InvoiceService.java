package com.aquatrack.billing.service;

import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.billing.dto.request.GenerateInvoiceRequest;
import com.aquatrack.billing.dto.response.BillingWindowResponse;
import com.aquatrack.billing.dto.response.InvoiceDetails;
import com.aquatrack.billing.dto.response.InvoiceSummary;
import com.aquatrack.billing.dto.response.InvoicedRangeResponse;
import com.aquatrack.billing.entity.Invoice;
import com.aquatrack.billing.entity.InvoiceLineItem;
import com.aquatrack.billing.mapper.InvoiceMapper;
import com.aquatrack.billing.repository.InvoiceRepository;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.DeliveryStatus;
import com.aquatrack.common.enums.InvoiceStatus;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.common.exception.ValidationException;
import com.aquatrack.delivery.entity.DeliveryLog;
import com.aquatrack.delivery.repository.DeliveryLogRepository;
import com.aquatrack.subscription.entity.Subscription;
import com.aquatrack.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DeliveryLogRepository deliveryLogRepository;
    private final CurrentUserProvider currentUserProvider;
    private final InvoiceMapper invoiceMapper;

    @Transactional
    public InvoiceDetails generateInvoice(GenerateInvoiceRequest request) {
        Long ownerId = currentUserProvider.getCurrentUserId();

        Subscription subscription = subscriptionRepository.findById(request.subscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription Not Found"));

        if (!subscription.getPlant().getPlantOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You do not own this plant");
        }

        LocalDate periodStart = request.periodStart();
        LocalDate periodEnd = request.periodEnd();

        if (periodEnd.isBefore(periodStart)) {
            throw new ValidationException("Period end cannot be before period start");
        }
        if (periodStart.isBefore(subscription.getStartDate())) {
            throw new ValidationException("This subscription only started on " + subscription.getStartDate());
        }

        List<Invoice> existingInvoices = invoiceRepository
                .findBySubscription_IdOrderByPeriodStartAsc(subscription.getId());

        for (Invoice existing : existingInvoices) {
            boolean overlaps = !periodEnd.isBefore(existing.getPeriodStart())
                    && !periodStart.isAfter(existing.getPeriodEnd());
            if (overlaps) {
                throw new ValidationException(
                        "This period overlaps INV-" + existing.getId() + " ("
                                + existing.getPeriodStart() + " to " + existing.getPeriodEnd() + ")");
            }
        }

        List<DeliveryLog> logs = deliveryLogRepository
                .findBySubscription_IdAndDeliveryDateBetweenOrderByDeliveryDateAsc(
                        subscription.getId(), periodStart, periodEnd);

        if (logs.isEmpty()) {
            throw new ValidationException("No deliveries logged between " + periodStart + " and " + periodEnd);
        }

        Double pricePerCane = subscription.getPlant().getPricePerCane();
        List<InvoiceLineItem> lineItems = new ArrayList<>();
        int totalCans = 0;
        double totalAmount = 0.0;

        for (DeliveryLog deliveryLog : logs) {
            boolean billable = deliveryLog.getStatus() == DeliveryStatus.DELIVERED;
            int cans = billable ? deliveryLog.getDeliveredCans() : 0;
            double lineAmount = cans * pricePerCane;

            lineItems.add(InvoiceLineItem.builder()
                    .deliveryDate(deliveryLog.getDeliveryDate())
                    .deliveredCans(deliveryLog.getDeliveredCans())
                    .status(deliveryLog.getStatus())
                    .lineAmount(lineAmount)
                    .build());

            totalCans += cans;
            totalAmount += lineAmount;
        }

        Invoice invoice = Invoice.builder()
                .subscription(subscription)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .pricePerCane(pricePerCane)
                .totalCans(totalCans)
                .totalAmount(totalAmount)
                .build();

        lineItems.forEach(li -> li.setInvoice(invoice));
        invoice.setLineItems(lineItems);

        invoiceRepository.save(invoice);
        log.info("Invoice generated for subscription {} covering {} to {}",
                subscription.getId(), periodStart, periodEnd);

        return invoiceMapper.toDetails(invoice);
    }

    @Transactional(readOnly = true)
    public BillingWindowResponse getBillingWindow(Long subscriptionId) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription Not Found"));

        if (!subscription.getPlant().getPlantOwner().getId().equals(ownerId)) {
            throw new AccessDeniedException("You do not own this plant");
        }

        List<Invoice> existing = invoiceRepository.findBySubscription_IdOrderByPeriodStartAsc(subscriptionId);

        List<InvoicedRangeResponse> ranges = existing.stream()
                .map(inv -> new InvoicedRangeResponse("INV-" + inv.getId(), inv.getPeriodStart(), inv.getPeriodEnd()))
                .toList();

        LocalDate suggestedStart = existing.isEmpty()
                ? subscription.getStartDate()
                : existing.get(existing.size() - 1).getPeriodEnd().plusDays(1);

        return new BillingWindowResponse(subscription.getStartDate(), suggestedStart, ranges);
    }
    @Transactional
    public void markInvoicePaid(Long id) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Invoice invoice = invoiceRepository.findByIdAndSubscription_Plant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice Not Found"));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new ValidationException("Invoice is already marked paid");
        }

        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaidAt(LocalDateTime.now());
        invoiceRepository.save(invoice);

        log.info("Invoice {} marked paid", id);
    }

    @Transactional(readOnly = true)
    public InvoiceDetails getCustomerInvoiceDetails(Long id) {
        Long customerId = currentUserProvider.getCurrentUserId();
        Invoice invoice = invoiceRepository.getByIdWithDetails(id)
                .filter(inv -> inv.getSubscription().getCustomer().getId().equals(customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Invoice Not Found"));
        return invoiceMapper.toDetails(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceDetails getOwnerInvoiceDetails(Long id) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Invoice invoice = invoiceRepository.getByIdWithDetails(id)
                .filter(inv -> inv.getSubscription().getPlant().getPlantOwner().getId().equals(ownerId))
                .orElseThrow(() -> new ResourceNotFoundException("Invoice Not Found"));
        return invoiceMapper.toDetails(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceDetails getAdminInvoiceDetails(Long id) {
        Invoice invoice = invoiceRepository.getByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice Not Found"));
        return invoiceMapper.toDetails(invoice);
    }

    @Transactional(readOnly = true)
    public PageResponse<InvoiceSummary> getCustomerInvoices(InvoiceStatus status, Pageable pageable) {
        Long customerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(invoiceRepository.customerInvoiceSummary(customerId, status, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<InvoiceSummary> getOwnerInvoices(Long plantId, Long subscriptionId,
                                                         InvoiceStatus status, String customerName,
                                                         Pageable pageable) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(invoiceRepository.ownerInvoiceSummary(
                plantId, ownerId, subscriptionId, status, customerName, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<InvoiceSummary> getAdminInvoices(String plantName, String customerName,
                                                         InvoiceStatus status, Pageable pageable) {
        return new PageResponse<>(invoiceRepository.adminInvoiceSummary(plantName, customerName, status, pageable));
    }
}