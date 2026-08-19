package com.aquatrack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "availability_areas", uniqueConstraints =
@UniqueConstraint(columnNames = {
        "plant_id", "area_id"}
    )
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class AvailabilityArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plant_id", nullable = false)
    private Plant plant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;

    @Builder.Default
    @Column(nullable = false)
    private Double deliveryCharges =  0.0;

}
