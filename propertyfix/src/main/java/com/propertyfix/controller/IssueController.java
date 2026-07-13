package com.propertyfix.controller;

import com.propertyfix.dto.*;
import com.propertyfix.enums.IssueStatus;
import com.propertyfix.model.Issue;
import com.propertyfix.model.StatusUpdate;
import com.propertyfix.model.User;
import com.propertyfix.model.Property;
import com.propertyfix.repository.IssueRepository;
import com.propertyfix.repository.PropertyRepository;
import com.propertyfix.repository.UserRepository;
import com.propertyfix.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final JwtUtil jwtUtil;

    // ── GET ALL ────────────────────────────────────────────────────────
    @GetMapping
    public List<IssueDto> getAll() {
        return issueRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueDto> getById(@PathVariable Long id) {
        return issueRepository.findById(id)
                .map(i -> ResponseEntity.ok(toDto(i)))
                .orElse(ResponseEntity.notFound().build());
    }

    // ── TENANT endpoints ────────────────────────────────────────────────
    @GetMapping("/my")
    public List<IssueDto> getMyIssues(@RequestHeader("Authorization") String token) {
        Long userId = getUserIdFromToken(token);
        return issueRepository.findByTenantId(userId).stream().map(this::toDto).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<?> createIssue(@RequestBody CreateIssueReq req,
                                          @RequestHeader("Authorization") String token) {
        Long tenantId = getUserIdFromToken(token);
        User tenant = userRepository.findById(tenantId).orElseThrow();

        Issue issue = Issue.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .priority(req.getPriority())
                .status(IssueStatus.OPEN)
                .tenantId(tenantId)
                .propertyId(req.getPropertyId() != null ? req.getPropertyId() : tenant.getPropertyId())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .statusUpdates(List.of(StatusUpdate.builder()
                        .message("Issue reported by tenant.")
                        .updatedBy(tenant.getName())
                        .updatedAt(LocalDateTime.now())
                        .build()))
                .build();

        return ResponseEntity.ok(toDto(issueRepository.save(issue)));
    }

    // ── OWNER endpoints ────────────────────────────────────────────────
    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> assignTechnician(@PathVariable Long id,
                                               @RequestBody AssignIssueReq req) {
        return issueRepository.findById(id).map(issue -> {
            issue.setTechnicianId(req.getTechnicianId());
            if (issue.getStatus() == IssueStatus.OPEN) {
                issue.setStatus(IssueStatus.IN_PROGRESS);
            }
            String techName = req.getTechnicianId() != null
                    ? userRepository.findById(req.getTechnicianId()).map(User::getName).orElse("Technician")
                    : "Technician";
            issue.getStatusUpdates().add(StatusUpdate.builder()
                    .message("Assigned to " + techName + ".")
                    .updatedBy("Admin")
                    .updatedAt(LocalDateTime.now())
                    .build());
            return ResponseEntity.ok(toDto(issueRepository.save(issue)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                           @RequestBody StatusUpdateReq req) {
        return issueRepository.findById(id).map(issue -> {
            if (req.getNewStatus() != null) issue.setStatus(req.getNewStatus());
            if (req.getMessage() != null && !req.getMessage().isBlank()) {
                issue.getStatusUpdates().add(StatusUpdate.builder()
                        .message(req.getMessage())
                        .updatedBy("Admin")
                        .updatedAt(LocalDateTime.now())
                        .build());
            }
            return ResponseEntity.ok(toDto(issueRepository.save(issue)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!issueRepository.existsById(id)) return ResponseEntity.notFound().build();
        issueRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ── TECHNICIAN endpoints ────────────────────────────────────────────
    @GetMapping("/assigned")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public List<IssueDto> getAssignedIssues(@RequestHeader("Authorization") String token) {
        Long techId = getUserIdFromToken(token);
        return issueRepository.findByTechnicianId(techId).stream().map(this::toDto).toList();
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<?> resolve(@PathVariable Long id,
                                     @RequestHeader("Authorization") String token) {
        Long techId = getUserIdFromToken(token);
        return issueRepository.findById(id).map(issue -> {
            if (!techId.equals(issue.getTechnicianId())) {
                return ResponseEntity.status(403).body("Not your task");
            }
            issue.setStatus(IssueStatus.RESOLVED);
            String techName = userRepository.findById(techId).map(User::getName).orElse("Technician");
            issue.getStatusUpdates().add(StatusUpdate.builder()
                    .message("Task marked resolved by technician.")
                    .updatedBy(techName)
                    .updatedAt(LocalDateTime.now())
                    .build());
            return ResponseEntity.ok(toDto(issueRepository.save(issue)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/feedback")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<?> submitFeedback(@PathVariable Long id,
                                             @RequestBody FeedbackReq req,
                                             @RequestHeader("Authorization") String token) {
        Long techId = getUserIdFromToken(token);
        return issueRepository.findById(id).map(issue -> {
            if (!techId.equals(issue.getTechnicianId())) {
                return ResponseEntity.status(403).body("Not your task");
            }
            issue.setFeedback(req.getFeedback());
            if (req.getNewStatus() != null) issue.setStatus(req.getNewStatus());
            String techName = userRepository.findById(techId).map(User::getName).orElse("Technician");
            issue.getStatusUpdates().add(StatusUpdate.builder()
                    .message("Technician feedback submitted.")
                    .updatedBy(techName)
                    .updatedAt(LocalDateTime.now())
                    .build());
            return ResponseEntity.ok(toDto(issueRepository.save(issue)));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ── TENANT status update ────────────────────────────────────────────
    @PostMapping("/{id}/update")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<?> tenantUpdate(@PathVariable Long id,
                                          @RequestBody StatusUpdateReq req,
                                          @RequestHeader("Authorization") String token) {
        Long tenantId = getUserIdFromToken(token);
        return issueRepository.findById(id).map(issue -> {
            if (!tenantId.equals(issue.getTenantId())) {
                return ResponseEntity.status(403).body("Not your issue");
            }
            String tenantName = userRepository.findById(tenantId).map(User::getName).orElse("Tenant");
            issue.getStatusUpdates().add(StatusUpdate.builder()
                    .message("Tenant update: " + req.getMessage())
                    .updatedBy(tenantName)
                    .updatedAt(LocalDateTime.now())
                    .build());
            return ResponseEntity.ok(toDto(issueRepository.save(issue)));
        }).orElse(ResponseEntity.notFound().build());
    }

    // ── HELPER ─────────────────────────────────────────────────────────
    private Long getUserIdFromToken(String authHeader) {
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
        String email = jwtUtil.getEmailFromToken(token);
        return userRepository.findByEmail(email).map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private IssueDto toDto(Issue i) {
        String tenantName = i.getTenantId() != null
                ? userRepository.findById(i.getTenantId()).map(User::getName).orElse(null) : null;
        String propertyName = i.getPropertyId() != null
                ? propertyRepository.findById(i.getPropertyId()).map(Property::getName).orElse(null) : null;
        String techName = i.getTechnicianId() != null
                ? userRepository.findById(i.getTechnicianId()).map(User::getName).orElse(null) : null;

        return IssueDto.builder()
                .id(i.getId())
                .title(i.getTitle())
                .description(i.getDescription())
                .priority(i.getPriority().name())
                .status(i.getStatus().name())
                .tenantId(i.getTenantId())
                .tenantName(tenantName)
                .propertyId(i.getPropertyId())
                .propertyName(propertyName)
                .technicianId(i.getTechnicianId())
                .technicianName(techName)
                .feedback(i.getFeedback())
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .statusUpdates(i.getStatusUpdates())
                .build();
    }
}
