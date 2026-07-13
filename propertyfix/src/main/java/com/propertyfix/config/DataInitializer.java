package com.propertyfix.config;

import com.propertyfix.enums.IssueStatus;
import com.propertyfix.enums.Priority;
import com.propertyfix.enums.Role;
import com.propertyfix.model.*;
import com.propertyfix.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final IssueRepository issueRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        log.info("Seeding initial demo data...");

        // ── Owner ──────────────────────────────────────────────────────
        User owner = userRepository.save(User.builder()
                .name("Admin Owner")
                .email("admin@propertyfix.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.OWNER)
                .phone("9800000000")
                .build());

        // ── Tenants ────────────────────────────────────────────────────
        User tenant1 = userRepository.save(User.builder()
                .name("Rahul Sharma")
                .email("rahul@email.com")
                .password(passwordEncoder.encode("tenant123"))
                .role(Role.TENANT)
                .phone("9876543210")
                .build());

        User tenant2 = userRepository.save(User.builder()
                .name("Priya Mehta")
                .email("priya@email.com")
                .password(passwordEncoder.encode("tenant123"))
                .role(Role.TENANT)
                .phone("9876543211")
                .build());

        // ── Technicians ────────────────────────────────────────────────
        User tech1 = userRepository.save(User.builder()
                .name("Suresh Kumar")
                .email("suresh@tech.com")
                .password(passwordEncoder.encode("tech123"))
                .role(Role.TECHNICIAN)
                .phone("9812345678")
                .specialty("Plumbing")
                .techStatus("available")
                .build());

        User tech2 = userRepository.save(User.builder()
                .name("Arjun Patel")
                .email("arjun@tech.com")
                .password(passwordEncoder.encode("tech123"))
                .role(Role.TECHNICIAN)
                .phone("9812345679")
                .specialty("Electrical")
                .techStatus("busy")
                .build());

        User tech3 = userRepository.save(User.builder()
                .name("Manoj Singh")
                .email("manoj@tech.com")
                .password(passwordEncoder.encode("tech123"))
                .role(Role.TECHNICIAN)
                .phone("9812345680")
                .specialty("Carpentry")
                .techStatus("available")
                .build());

        // ── Properties ─────────────────────────────────────────────────
        Property p1 = propertyRepository.save(Property.builder()
                .name("Sunrise Apartments")
                .address("Sector 12, Pimpri, Pune")
                .type("Apartment")
                .status("occupied")
                .units("2B2B")
                .tenantId(tenant1.getId())
                .build());

        Property p2 = propertyRepository.save(Property.builder()
                .name("Green Valley Villa")
                .address("Chinchwad, Pune")
                .type("Villa")
                .status("vacant")
                .units("4B3B")
                .build());

        Property p3 = propertyRepository.save(Property.builder()
                .name("City Centre Office")
                .address("Aundh, Pune")
                .type("Commercial")
                .status("occupied")
                .units("1200 sqft")
                .tenantId(tenant2.getId())
                .build());

        // Update tenants with their property IDs
        tenant1.setPropertyId(p1.getId());
        tenant2.setPropertyId(p3.getId());
        userRepository.saveAll(List.of(tenant1, tenant2));

        // ── Issues ─────────────────────────────────────────────────────
        Issue i1 = issueRepository.save(Issue.builder()
                .title("Leaking bathroom tap")
                .description("The bathroom tap has been leaking for 3 days causing water wastage.")
                .priority(Priority.HIGH)
                .status(IssueStatus.IN_PROGRESS)
                .tenantId(tenant1.getId())
                .propertyId(p1.getId())
                .technicianId(tech1.getId())
                .feedback("Identified the issue — faulty washer. Will fix tomorrow.")
                .createdAt(LocalDateTime.now().minusDays(3))
                .updatedAt(LocalDateTime.now())
                .statusUpdates(List.of(
                        StatusUpdate.builder().message("Issue opened by tenant.").updatedBy("Rahul Sharma").updatedAt(LocalDateTime.now().minusDays(3)).build(),
                        StatusUpdate.builder().message("Assigned to Suresh Kumar (Plumbing).").updatedBy("Admin").updatedAt(LocalDateTime.now().minusDays(2)).build(),
                        StatusUpdate.builder().message("Technician is working on it.").updatedBy("Suresh Kumar").updatedAt(LocalDateTime.now().minusDays(1)).build()
                ))
                .build());

        Issue i2 = issueRepository.save(Issue.builder()
                .title("AC not cooling properly")
                .description("Air conditioner unit is running but not cooling the room.")
                .priority(Priority.MEDIUM)
                .status(IssueStatus.OPEN)
                .tenantId(tenant2.getId())
                .propertyId(p3.getId())
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now())
                .statusUpdates(List.of(
                        StatusUpdate.builder().message("Issue reported by tenant.").updatedBy("Priya Mehta").updatedAt(LocalDateTime.now().minusDays(1)).build()
                ))
                .build());

        Issue i3 = issueRepository.save(Issue.builder()
                .title("Broken window latch")
                .description("The latch on the bedroom window is broken and cannot be locked.")
                .priority(Priority.LOW)
                .status(IssueStatus.RESOLVED)
                .tenantId(tenant1.getId())
                .propertyId(p1.getId())
                .technicianId(tech3.getId())
                .feedback("Replaced the latch. All windows are secure now.")
                .createdAt(LocalDateTime.now().minusDays(7))
                .updatedAt(LocalDateTime.now())
                .statusUpdates(List.of(
                        StatusUpdate.builder().message("Issue opened.").updatedBy("Rahul Sharma").updatedAt(LocalDateTime.now().minusDays(7)).build(),
                        StatusUpdate.builder().message("Resolved by Manoj Singh.").updatedBy("Manoj Singh").updatedAt(LocalDateTime.now().minusDays(5)).build()
                ))
                .build());

        log.info("Demo data seeded successfully!");
        log.info("Login credentials:");
        log.info("  Owner:      admin@propertyfix.com / admin123");
        log.info("  Tenant 1:   rahul@email.com / tenant123");
        log.info("  Tenant 2:   priya@email.com / tenant123");
        log.info("  Tech 1:     suresh@tech.com / tech123");
        log.info("  Tech 2:     arjun@tech.com / tech123");
    }
}
