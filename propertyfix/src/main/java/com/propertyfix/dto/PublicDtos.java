package com.propertyfix.dto;

import com.propertyfix.enums.IssueStatus;
import com.propertyfix.enums.Priority;
import com.propertyfix.enums.Role;
import com.propertyfix.model.StatusUpdate;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

// AUTH
@Data @NoArgsConstructor @AllArgsConstructor
public class LoginReq {
    private String email;
    private String password;
}

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginResp {
    private String token;
    private String type;
    private Long id;
    private String name;
    private String email;
    private String role;
    private Long propertyId;
}

// USER
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String role;
    private String phone;
    private Long propertyId;
    private String specialty;
    private String techStatus;
}

@Data @NoArgsConstructor @AllArgsConstructor
public class CreateUserReq {
    private String name;
    private String email;
    private String password;
    private String phone;
    private Role role;
    private Long propertyId;
    private String specialty;
    private String techStatus;
}

// PROPERTY
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PropertyDto {
    private Long id;
    private String name;
    private String address;
    private String type;
    private String status;
    private String units;
    private String description;
    private Long tenantId;
    private String tenantName;
}

@Data @NoArgsConstructor @AllArgsConstructor
public class CreatePropertyReq {
    private String name;
    private String address;
    private String type;
    private String status;
    private String units;
    private String description;
    private Long tenantId;
}

// ISSUE
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class IssueDto {
    private Long id;
    private String title;
    private String description;
    private String priority;
    private String status;
    private Long tenantId;
    private String tenantName;
    private Long propertyId;
    private String propertyName;
    private Long technicianId;
    private String technicianName;
    private String feedback;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<StatusUpdate> statusUpdates;
}

@Data @NoArgsConstructor @AllArgsConstructor
public class CreateIssueReq {
    private String title;
    private String description;
    private Priority priority;
    private Long propertyId;
}

@Data @NoArgsConstructor @AllArgsConstructor
public class AssignIssueReq {
    private Long technicianId;
}

@Data @NoArgsConstructor @AllArgsConstructor
public class StatusUpdateReq {
    private String message;
    private IssueStatus newStatus;
}

@Data @NoArgsConstructor @AllArgsConstructor
public class FeedbackReq {
    private String feedback;
    private IssueStatus newStatus;
}

// DASHBOARD
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardStats {
    private long totalProperties;
    private long occupiedProperties;
    private long vacantProperties;
    private long totalTenants;
    private long totalTechnicians;
    private long totalIssues;
    private long openIssues;
    private long inProgressIssues;
    private long resolvedIssues;
}
