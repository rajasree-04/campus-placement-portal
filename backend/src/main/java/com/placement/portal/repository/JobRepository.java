package com.placement.portal.repository;

import com.placement.portal.entity.Job;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface JobRepository extends JpaRepository<Job, Long> {
    long countByStatus(Job.Status status);
    List<Job> findByDrive_DriveIdOrderByJobIdAsc(Long driveId);
    // JobService renders companyName for every row. Fetch it with each job to
    // avoid issuing one additional SELECT per distinct company (N+1).
    @EntityGraph(attributePaths = "company")
    List<Job> findAllByOrderByJobIdAsc();
    List<Job> findByCompany_CompanyIdOrderByJobIdAsc(Long companyId);
}
