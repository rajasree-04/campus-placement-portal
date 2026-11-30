package com.placement.portal.service;

import com.placement.portal.dto.JobResponse;
import com.placement.portal.dto.RecruiterJobRequest;
import com.placement.portal.entity.*;
import com.placement.portal.repository.JobRepository;
import com.placement.portal.repository.RecruiterProfileRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RecruiterJobService {
    private final RecruiterProfileRepository recruiters;
    private final JobRepository jobs;

    public RecruiterJobService(RecruiterProfileRepository recruiters, JobRepository jobs) {
        this.recruiters = recruiters;
        this.jobs = jobs;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> myJobs(Long authenticatedUserId) {
        Long companyId = companyFor(authenticatedUserId).getCompanyId();
        return jobs.findByCompany_CompanyIdOrderByJobIdAsc(companyId)
                .stream().map(this::response).toList();
    }

    @Transactional
    public JobResponse create(Long authenticatedUserId, RecruiterJobRequest request) {
        Company company = companyFor(authenticatedUserId);
        Job.Status status = parseStatus(request.status());
        Job job = new Job(company, request.jobTitle().trim(), request.jobDescription(),
                request.minimumCgpa(), request.salaryLpa(), request.applicationDeadline(), status);
        return response(jobs.saveAndFlush(job));
    }

    @Transactional
    public JobResponse update(Long authenticatedUserId, Long jobId, RecruiterJobRequest request) {
        Long companyId = companyFor(authenticatedUserId).getCompanyId();
        Job job = jobs.findById(jobId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
        // IMPORTANT: ownership is checked before changes are made.
        if (!job.getCompany().getCompanyId().equals(companyId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }
        job.update(request.jobTitle().trim(), request.jobDescription(), request.minimumCgpa(),
                request.salaryLpa(), request.applicationDeadline(), parseStatus(request.status()));
        return response(jobs.saveAndFlush(job));
    }

    private Company companyFor(Long userId) {
        return recruiters.findByUser_UserId(userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Recruiter company association required"))
            .getCompany();
    }

    private Job.Status parseStatus(String raw) {
        try { return Job.Status.valueOf(raw.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "status must be OPEN or CLOSED");
        }
    }

    private JobResponse response(Job job) {
        return new JobResponse(job.getJobId(), job.getCompany().getCompanyName(),
            job.getJobTitle(), job.getMinimumCgpa(), job.getSalaryLpa(),
            job.getApplicationDeadline(), job.getStatus().name());
    }
}
