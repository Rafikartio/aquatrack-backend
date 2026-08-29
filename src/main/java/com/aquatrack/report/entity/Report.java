package com.aquatrack.report.entity;

import com.aquatrack.common.enums.ReportCategory;
import com.aquatrack.common.enums.ReportStatus;
import com.aquatrack.plant.entity.Plant;
import com.aquatrack.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReportCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    private User reporter; // null only for anonymous SUPPORT_REQUEST

    private String reporterName;    // set only when reporter is null
    private String reporterContact; // set only when reporter is null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plant_id")
    private Plant plant; // required for PLANT_COMPLAINT, optional for OWNER_ISSUE, always null for SUPPORT_REQUEST

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, length = 2000)
    private String message;

    @Builder.Default
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReportStatus status = ReportStatus.OPEN;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    @Column(length = 1000)
    private String resolutionNote;
}