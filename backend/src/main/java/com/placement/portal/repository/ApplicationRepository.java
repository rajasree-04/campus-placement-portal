package com.placement.portal.repository;

import com.placement.portal.entity.Application;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    @Query("select count(distinct a.student.studentId) from Application a")
    long countDistinctApplicants();

    @Query("select a.status, count(a) from Application a group by a.status")
    List<Object[]> countGroupedByStatus();

    boolean existsByStudent_StudentIdAndJob_JobId(Long studentId, Long jobId);
    List<Application> findByStudent_StudentIdOrderByApplicationIdDesc(Long studentId);
    List<Application> findByJob_JobIdOrderByApplicationIdAsc(Long jobId);
}
