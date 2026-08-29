package com.aquatrack.report.service;

import com.aquatrack.auth.security.jwt.CurrentUserProvider;
import com.aquatrack.common.dto.PageResponse;
import com.aquatrack.common.enums.ReportCategory;
import com.aquatrack.common.enums.ReportStatus;
import com.aquatrack.common.exception.ResourceNotFoundException;
import com.aquatrack.common.exception.ValidationException;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.plant.repository.PlantRepository;
import com.aquatrack.report.dto.request.*;
import com.aquatrack.report.dto.response.ReportDetails;
import com.aquatrack.report.dto.response.ReportSummary;
import com.aquatrack.report.entity.Report;
import com.aquatrack.report.mapper.ReportMapper;
import com.aquatrack.report.repository.ReportRepository;
import com.aquatrack.user.entity.User;
import com.aquatrack.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final ReportMapper reportMapper;

    @Transactional
    public ReportDetails createPlantComplaint(CreatePlantComplaintRequest request) {
        Long customerId = currentUserProvider.getCurrentUserId();
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer Not Found"));

        Plant plant = plantRepository.findById(request.plantId())
                .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));

        Report report = Report.builder()
                .category(ReportCategory.PLANT_COMPLAINT)
                .reporter(customer)
                .plant(plant)
                .subject(request.subject())
                .message(request.message())
                .build();

        reportRepository.save(report);
        log.info("Plant complaint filed by customer {} against plant {}", customerId, plant.getPlantName());
        return reportMapper.toDetails(report);
    }

    @Transactional
    public ReportDetails createSupportReport(CreateSupportReportRequest request) {
        Report report = Report.builder()
                .category(ReportCategory.SUPPORT_REQUEST)
                .reporterName(request.reporterName())
                .reporterContact(request.reporterContact())
                .subject(request.subject())
                .message(request.message())
                .build();

        reportRepository.save(report);
        log.info("Anonymous support report filed: {}", request.subject());
        return reportMapper.toDetails(report);
    }

    @Transactional
    public ReportDetails createOwnerIssue(CreateOwnerIssueRequest request) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner Not Found"));

        Plant plant = null;
        if (request.plantId() != null) {
            plant = plantRepository.findByPlantOwnerIdAndId(ownerId, request.plantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Plant Not Found"));
        }

        Report report = Report.builder()
                .category(ReportCategory.OWNER_ISSUE)
                .reporter(owner)
                .plant(plant)
                .subject(request.subject())
                .message(request.message())
                .build();

        reportRepository.save(report);
        log.info("Owner issue filed by owner {}", ownerId);
        return reportMapper.toDetails(report);
    }

    @Transactional
    public void resolveAsOwner(Long id, ResolveReportRequest request) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Report report = reportRepository.findByIdAndPlant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Report Not Found"));
        applyResolution(report, request);
    }

    @Transactional
    public void resolveAsAdmin(Long id, ResolveReportRequest request) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report Not Found"));
        applyResolution(report, request);
    }

    private void applyResolution(Report report, ResolveReportRequest request) {
        if (report.getStatus() != ReportStatus.OPEN) {
            throw new ValidationException("This report has already been closed");
        }
        if (request.status() == ReportStatus.OPEN) {
            throw new ValidationException("Cannot set a report back to open");
        }
        report.setStatus(request.status());
        report.setResolutionNote(request.resolutionNote());
        report.setResolvedAt(LocalDateTime.now());
        reportRepository.save(report);
        log.info("Report {} closed with status {}", report.getId(), request.status());
    }

    @Transactional(readOnly = true)
    public ReportDetails getMyReportDetails(Long id) {
        Long userId = currentUserProvider.getCurrentUserId();
        Report report = reportRepository.getByIdWithDetails(id)
                .filter(r -> r.getReporter() != null && r.getReporter().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Report Not Found"));
        return reportMapper.toDetails(report);
    }

    @Transactional(readOnly = true)
    public ReportDetails getOwnerReportDetails(Long id) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        Report report = reportRepository.findByIdAndPlant_PlantOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Report Not Found"));
        return reportMapper.toDetails(report);
    }

    @Transactional(readOnly = true)
    public ReportDetails getAdminReportDetails(Long id) {
        Report report = reportRepository.getByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report Not Found"));
        return reportMapper.toDetails(report);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportSummary> getMyReports(Pageable pageable) {
        Long userId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(reportRepository.myReportSummary(userId, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportSummary> getOwnerReports(Long plantId, ReportStatus status, Pageable pageable) {
        Long ownerId = currentUserProvider.getCurrentUserId();
        return new PageResponse<>(reportRepository.ownerReportSummary(ownerId, plantId, status, pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportSummary> getAdminReports(ReportCategory category, ReportStatus status, Pageable pageable) {
        return new PageResponse<>(reportRepository.adminReportSummary(category, status, pageable));
    }
}