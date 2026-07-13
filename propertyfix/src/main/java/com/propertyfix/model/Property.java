package com.propertyfix.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String type;   // Apartment, Villa, Commercial

    private String status; // occupied, vacant

    private String units;  // e.g., "2B2B", "1200 sqft"

    private String description;

    @Column(name = "tenant_id")
    private Long tenantId;
}
