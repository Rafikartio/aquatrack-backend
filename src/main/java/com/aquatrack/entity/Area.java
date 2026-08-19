package com.aquatrack.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "areas", uniqueConstraints =
@UniqueConstraint(
        columnNames = {"name","city"}
    )
)
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String city;
}
