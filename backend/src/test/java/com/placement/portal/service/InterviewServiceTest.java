package com.placement.portal.service;
import com.placement.portal.dto.InterviewRequest;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class InterviewServiceTest {
 @Test void refusesNonShortlistedApplicant(){
  InterviewScheduleRepository interviews=mock(InterviewScheduleRepository.class);
  ApplicationRepository applications=mock(ApplicationRepository.class);
  RecruiterProfileRepository recruiters=mock(RecruiterProfileRepository.class);
  RecruiterProfile recruiter=mock(RecruiterProfile.class);
  Company company=mock(Company.class);
  Application application=mock(Application.class);
  Job job=mock(Job.class);
  when(recruiters.findByUser_UserId(7L)).thenReturn(Optional.of(recruiter));
  when(recruiter.getCompany()).thenReturn(company);when(company.getCompanyId()).thenReturn(1L);
  when(applications.findById(9L)).thenReturn(Optional.of(application));
  when(application.getJob()).thenReturn(job);when(job.getJobId()).thenReturn(3L);
  when(job.getCompany()).thenReturn(company);when(application.getStatus()).thenReturn(Application.Status.APPLIED);
  InterviewService service=new InterviewService(interviews,applications,recruiters);
  var req=new InterviewRequest("Round 1",LocalDateTime.of(2028,1,1,12,0),"ONLINE","Demo meeting");
  ResponseStatusException error=assertThrows(ResponseStatusException.class,()->service.schedule(7L,3L,9L,req));
  assertEquals(409,error.getStatusCode().value());verify(interviews,never()).saveAndFlush(any());
 }
}
