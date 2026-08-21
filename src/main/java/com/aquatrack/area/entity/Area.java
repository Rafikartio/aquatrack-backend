package com.aquatrack.area.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "areas", uniqueConstraints =
@UniqueConstraint(
        columnNames = {"name","city"}
    )
)
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String areaName;

    @Column(nullable = false)
    private String city;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
