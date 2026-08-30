package com.aquatrack.report.repository;

import com.aquatrack.common.dto.PlantCountRow;
import com.aquatrack.common.enums.ReportCategory;
import com.aquatrack.common.enums.ReportStatus;
import com.aquatrack.report.dto.response.ReportSummary;
import com.aquatrack.report.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Optional<Report> findByIdAndPlant_PlantOwner_Id(Long id, Long ownerId);

    @Query("""
        SELECT r FROM Report r
        LEFT JOIN FETCH r.plant p
        LEFT JOIN FETCH r.reporter u
        WHERE r.id = :id
    """)
    Optional<Report> getByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT new com.aquatrack.report.dto.response.ReportSummary(
            r.id, r.category, r.subject, p.plantName,
            COALESCE(u.username, r.reporterName), r.status, r.createdAt
        )
        FROM Report r
        LEFT JOIN r.plant p
        LEFT JOIN r.reporter u
        WHERE u.id = :reporterId
        ORDER BY r.createdAt DESC
    """)
    Page<ReportSummary> myReportSummary(@Param("reporterId") Long reporterId, Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.report.dto.response.ReportSummary(
            r.id, r.category, r.subject, p.plantName,
            COALESCE(u.username, r.reporterName), r.status, r.createdAt
        )
        FROM Report r
        LEFT JOIN r.plant p
        LEFT JOIN r.reporter u
        WHERE r.category = com.aquatrack.common.enums.ReportCategory.PLANT_COMPLAINT
        AND p.plantOwner.id = :ownerId
        AND (:status IS NULL OR r.status = :status)
        AND (:plantId IS NULL OR p.id = :plantId)
        ORDER BY r.createdAt DESC
    """)
    Page<ReportSummary> ownerReportSummary(
            @Param("ownerId") Long ownerId,
            @Param("plantId") Long plantId,
            @Param("status") ReportStatus status,
            Pageable pageable);

    @Query("""
        SELECT new com.aquatrack.report.dto.response.ReportSummary(
            r.id, r.category, r.subject, p.plantName,
            COALESCE(u.username, r.reporterName), r.status, r.createdAt
        )
        FROM Report r
        LEFT JOIN r.plant p
        LEFT JOIN r.reporter u
        WHERE (:category IS NULL OR r.category = :category)
        AND (:status IS NULL OR r.status = :status)
        ORDER BY r.createdAt DESC
    """)
    Page<ReportSummary> adminReportSummary(
            @Param("category") ReportCategory category,
            @Param("status") ReportStatus status,
            Pageable pageable);

    long countByStatus(ReportStatus status);

    @Query("SELECT COUNT(r) FROM Report r " +
            "WHERE r.plant.plantOwner.id = :ownerId AND r.category = 'PLANT_COMPLAINT' AND r.status = 'OPEN'")
    long countOpenComplaintsForOwner(@Param("ownerId") Long ownerId);

    @Query("""
    SELECT new com.aquatrack.common.dto.PlantCountRow(r.plant.id, COUNT(r))
    FROM Report r
    WHERE r.plant.plantOwner.id = :ownerId AND r.category = 'PLANT_COMPLAINT' AND r.status = 'OPEN'
    GROUP BY r.plant.id
""")
    List<PlantCountRow> countOpenComplaintsGroupedByPlant(@Param("ownerId") Long ownerId);
}