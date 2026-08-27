package com.aquatrack.plant.entity;

import com.aquatrack.common.enums.PlantStatus;
import com.aquatrack.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plants")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String plantName;

    @Lob
    private String description;

    @OneToMany(mappedBy = "plant", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)

    private List<AvailabilityArea> availabilityAreas = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "owner_id")
    private User plantOwner;

    private Double pricePerCane;

    private String imagePublicId;
    private String imageUrl;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Builder.Default
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PlantStatus plantStatus = PlantStatus.PENDING;
}
