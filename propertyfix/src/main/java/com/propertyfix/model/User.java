package com.propertyfix.model;

import com.propertyfix.enums.Role;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String phone;

    // For tenants - links to property
    @Column(name = "property_id")
    private Long propertyId;

    // For technicians
    private String specialty;

    @Column(name = "tech_status")
    private String techStatus; // available, busy, off-duty
}
