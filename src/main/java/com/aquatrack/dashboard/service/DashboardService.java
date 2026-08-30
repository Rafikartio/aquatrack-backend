package com.aquatrack.dashboard.service;

import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.billing.repository.InvoiceRepository;
import com.aquatrack.common.dto.PlantCountRow;
import com.aquatrack.common.enums.*;
import com.aquatrack.dashboard.dto.*;
import com.aquatrack.order.repository.OrderRepository;
import com.aquatrack.subscription.repository.SubscriptionRepository;
import com.aquatrack.plant.dto.response.AdminPlantSummary;
import com.aquatrack.plant.dto.response.PlantIdentity;
import com.aquatrack.plant.repository.PlantRepository;
import com.aquatrack.report.dto.response.ReportSummary;
import com.aquatrack.report.repository.ReportRepository;
import com.aquatrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final ReportRepository reportRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard() {
        List<AdminPlantSummary> awaitingApproval = plantRepository
                .adminPlantSummary(PlantStatus.PENDING, PageRequest.of(0, 5))
                .getContent();

        List<ReportSummary> recentOpenReports = reportRepository
                .adminReportSummary(null, ReportStatus.OPEN, PageRequest.of(0, 5))
                .getContent();

        return new AdminDashboardResponse(
                userRepository.countByRole(UserRole.CUSTOMER),
                userRepository.countByRole(UserRole.PLANT_OWNER),
                plantRepository.count(),
                plantRepository.countByPlantStatus(PlantStatus.ACTIVE),
                plantRepository.countByPlantStatus(PlantStatus.PENDING),
                subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE),
                invoiceRepository.totalInvoicedAmountAllTime(),
                invoiceRepository.totalCollectedAllTime(),
                invoiceRepository.totalOutstandingAllTime(),
                invoiceRepository.countByStatus(InvoiceStatus.UNPAID),
                orderRepository.countByStatus(OrderStatus.PENDING),
                orderRepository.totalOrderRevenueAllTime(),
                reportRepository.countByStatus(ReportStatus.OPEN),
                awaitingApproval,
                recentOpenReports
        );
    }

    @Transactional(readOnly = true)
    public OwnerDashboardResponse getOwnerDashboard() {
        Long ownerId = currentUserProvider.getCurrentUserId();

        List<PlantIdentity> plants = plantRepository.findPlantIdentitiesByOwnerId(ownerId);

        Map<Long, Long> activeSubsByPlant = toMap(
                subscriptionRepository.countActiveSubscriptionsGroupedByPlant(ownerId));
        Map<Long, Long> pendingOrdersByPlant = toMap(
                orderRepository.countPendingOrdersGroupedByPlant(ownerId));
        Map<Long, Long> openComplaintsByPlant = toMap(
                reportRepository.countOpenComplaintsGroupedByPlant(ownerId));

        List<PlantPerformanceSummary> breakdown = plants.stream()
                .map(p -> new PlantPerformanceSummary(
                        p.id(),
                        p.plantName(),
                        p.status(),
                        activeSubsByPlant.getOrDefault(p.id(), 0L),
                        pendingOrdersByPlant.getOrDefault(p.id(), 0L),
                        openComplaintsByPlant.getOrDefault(p.id(), 0L)
                ))
                .toList();

        long activePlants = plants.stream().filter(p -> p.status() == PlantStatus.ACTIVE).count();
        long pendingApprovalPlants = plants.stream().filter(p -> p.status() == PlantStatus.PENDING).count();

        return new OwnerDashboardResponse(
                plants.size(),
                activePlants,
                pendingApprovalPlants,
                activeSubsByPlant.values().stream().mapToLong(Long::longValue).sum(),
                invoiceRepository.totalInvoicedAmountForOwner(ownerId),
                invoiceRepository.totalOutstandingForOwner(ownerId),
                invoiceRepository.countUnpaidForOwner(ownerId),
                orderRepository.countByStatusAndPlant_PlantOwner_Id(OrderStatus.PENDING, ownerId),
                orderRepository.totalOrderRevenueForOwner(ownerId),
                reportRepository.countOpenComplaintsForOwner(ownerId),
                breakdown
        );
    }

    private Map<Long, Long> toMap(List<PlantCountRow> rows) {
        Map<Long, Long> map = new HashMap<>();
        for (PlantCountRow row : rows) {
            map.put(row.plantId(), row.count());
        }
        return map;
    }
}