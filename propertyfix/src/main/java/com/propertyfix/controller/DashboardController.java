package com.propertyfix.controller;

import com.propertyfix.dto.DashboardStats;
import com.propertyfix.enums.IssueStatus;
import com.propertyfix.enums.Role;
import com.propertyfix.repository.IssueRepository;
import com.propertyfix.repository.PropertyRepository;
import com.propertyfix.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final IssueRepository issueRepository;

    @GetMapping("/stats")
    public DashboardStats getStats() {
        return DashboardStats.builder()
                .totalProperties(propertyRepository.count())
                .occupiedProperties(propertyRepository.countByStatus("occupied"))
                .vacantProperties(propertyRepository.countByStatus("vacant"))
                .totalTenants(userRepository.findByRole(Role.TENANT).size())
                .totalTechnicians(userRepository.findByRole(Role.TECHNICIAN).size())
                .totalIssues(issueRepository.count())
                .openIssues(issueRepository.countByStatus(IssueStatus.OPEN))
                .inProgressIssues(issueRepository.countByStatus(IssueStatus.IN_PROGRESS))
                .resolvedIssues(issueRepository.countByStatus(IssueStatus.RESOLVED))
                .build();
    }
}
