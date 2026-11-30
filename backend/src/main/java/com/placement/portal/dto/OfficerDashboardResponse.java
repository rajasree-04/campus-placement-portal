package com.placement.portal.dto;
import java.util.Map;
public record OfficerDashboardResponse(
    long registeredStudents,
    long completedStudentProfiles,
    long companies,
    long totalJobs,
    long openJobs,
    long totalApplications,
    long distinctApplicants,
    Map<String, Long> applicationStatuses
) { }
