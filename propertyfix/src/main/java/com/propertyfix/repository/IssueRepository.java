package com.propertyfix.repository;

import com.propertyfix.enums.IssueStatus;
import com.propertyfix.enums.Priority;
import com.propertyfix.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {
    List<Issue> findByTenantId(Long tenantId);
    List<Issue> findByPropertyId(Long propertyId);
    List<Issue> findByTechnicianId(Long technicianId);
    List<Issue> findByStatus(IssueStatus status);
    List<Issue> findByPriority(Priority priority);
    long countByStatus(IssueStatus status);
    long countByTechnicianId(Long technicianId);
}
