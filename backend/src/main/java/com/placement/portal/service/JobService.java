package com.placement.portal.service;

import com.placement.portal.dto.JobResponse;
import com.placement.portal.repository.JobRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobService {
    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getAllJobs() {
        return jobRepository.findAllByOrderByJobIdAsc().stream()
            .map(job -> new JobResponse(
                job.getJobId(),
                job.getCompany().getCompanyName(),
                job.getJobTitle(),
                job.getMinimumCgpa(),
                job.getSalaryLpa(),
                job.getApplicationDeadline(),
                job.getStatus().name()
            ))
            .toList();
    }
}
