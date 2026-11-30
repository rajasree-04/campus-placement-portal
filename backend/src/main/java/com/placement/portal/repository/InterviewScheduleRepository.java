package com.placement.portal.repository;
import com.placement.portal.entity.InterviewSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface InterviewScheduleRepository extends JpaRepository<InterviewSchedule,Long> {
 List<InterviewSchedule> findByApplication_ApplicationIdOrderByRoundNumberAsc(Long applicationId);
 List<InterviewSchedule> findByApplication_Student_User_UserIdOrderByScheduledAtAsc(Long userId);
 boolean existsByApplication_ApplicationIdAndRoundNumber(Long applicationId,Integer roundNumber);
}
