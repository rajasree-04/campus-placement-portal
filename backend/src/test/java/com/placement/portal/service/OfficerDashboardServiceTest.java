package com.placement.portal.service;

import com.placement.portal.dto.OfficerDashboardResponse;
import com.placement.portal.entity.Application;
import com.placement.portal.entity.Job;
import com.placement.portal.entity.User;
import com.placement.portal.repository.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OfficerDashboardServiceTest {
    @Test
    void countsAndGroupsApplicationsWithoutDoubleCountingApplicants() {
        UserRepository users = mock(UserRepository.class);
        StudentRepository students = mock(StudentRepository.class);
        CompanyRepository companies = mock(CompanyRepository.class);
        JobRepository jobs = mock(JobRepository.class);
        ApplicationRepository applications = mock(ApplicationRepository.class);
        when(users.countByRole(User.Role.STUDENT)).thenReturn(10L);
        when(students.count()).thenReturn(8L);
        when(companies.count()).thenReturn(2L);
        when(jobs.count()).thenReturn(5L);
        when(jobs.countByStatus(Job.Status.OPEN)).thenReturn(3L);
        when(applications.count()).thenReturn(7L);
        when(applications.countDistinctApplicants()).thenReturn(4L);
        when(applications.countGroupedByStatus()).thenReturn(List.of(
            new Object[]{Application.Status.APPLIED, 4L},
            new Object[]{Application.Status.SHORTLISTED, 2L},
            new Object[]{Application.Status.SELECTED, 1L}
        ));
        OfficerDashboardResponse result = new OfficerDashboardService(
            users, students, companies, jobs, applications).summary();
        assertEquals(10L, result.registeredStudents());
        assertEquals(8L, result.completedStudentProfiles());
        assertEquals(4L, result.distinctApplicants());
        assertEquals(4L, result.applicationStatuses().get("APPLIED"));
        assertEquals(0L, result.applicationStatuses().get("REJECTED"));
        assertEquals(1L, result.applicationStatuses().get("SELECTED"));
    }
}
