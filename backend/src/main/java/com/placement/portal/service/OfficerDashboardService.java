package com.placement.portal.service;

import com.placement.portal.dto.OfficerDashboardResponse;
import com.placement.portal.entity.Application;
import com.placement.portal.entity.Job;
import com.placement.portal.entity.User;
import com.placement.portal.repository.ApplicationRepository;
import com.placement.portal.repository.CompanyRepository;
import com.placement.portal.repository.JobRepository;
import com.placement.portal.repository.StudentRepository;
import com.placement.portal.repository.UserRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfficerDashboardService {
    private final UserRepository users;
    private final StudentRepository students;
    private final CompanyRepository companies;
    private final JobRepository jobs;
    private final ApplicationRepository applications;

    public OfficerDashboardService(UserRepository users, StudentRepository students,
            CompanyRepository companies, JobRepository jobs, ApplicationRepository applications) {
        this.users = users;
        this.students = students;
        this.companies = companies;
        this.jobs = jobs;
        this.applications = applications;
    }

    @Transactional(readOnly = true)
    public OfficerDashboardResponse summary() {
        Map<String, Long> statuses = new LinkedHashMap<>();
        for (Application.Status status : Application.Status.values()) {
            statuses.put(status.name(), 0L);
        }
        for (Object[] row : applications.countGroupedByStatus()) {
            Application.Status status = (Application.Status) row[0];
            statuses.put(status.name(), ((Number) row[1]).longValue());
        }
        return new OfficerDashboardResponse(
            users.countByRole(User.Role.STUDENT),
            students.count(),
            companies.count(),
            jobs.count(),
            jobs.countByStatus(Job.Status.OPEN),
            applications.count(),
            applications.countDistinctApplicants(),
            statuses
        );
    }
}
