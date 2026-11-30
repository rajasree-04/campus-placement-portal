package com.placement.portal.service;

import com.placement.portal.dto.*;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InterviewRoundsServiceTest {
    private final InterviewScheduleRepository interviews=mock(InterviewScheduleRepository.class);
    private final ApplicationRepository applications=mock(ApplicationRepository.class);
    private final RecruiterProfileRepository recruiters=mock(RecruiterProfileRepository.class);
    private final Clock clock=Clock.fixed(Instant.parse("2027-08-01T10:00:00Z"), ZoneOffset.UTC);
    private final InterviewService service=new InterviewService(interviews,applications,recruiters,clock);

    private Application permitApplication() {
        RecruiterProfile recruiter=mock(RecruiterProfile.class);
        Company company=mock(Company.class);
        Application application=mock(Application.class);
        Job job=mock(Job.class);
        when(recruiters.findByUser_UserId(7L)).thenReturn(Optional.of(recruiter));
        when(recruiter.getCompany()).thenReturn(company);
        when(company.getCompanyId()).thenReturn(1L);
        when(applications.findById(9L)).thenReturn(Optional.of(application));
        when(application.getJob()).thenReturn(job);
        when(job.getJobId()).thenReturn(3L);
        when(job.getCompany()).thenReturn(company);
        when(application.getStatus()).thenReturn(Application.Status.SHORTLISTED);
        return application;
    }

    @Test void cannotScheduleNextRoundUnlessPreviousPassed() {
        permitApplication();
        InterviewSchedule previous=mock(InterviewSchedule.class);
        when(previous.getStatus()).thenReturn(InterviewSchedule.Status.SCHEDULED);
        when(interviews.findByApplication_ApplicationIdOrderByRoundNumberAsc(9L)).thenReturn(List.of(previous));
        InterviewRequest req=new InterviewRequest("Round 2",LocalDateTime.of(2027,8,2,12,0),"ONLINE","Demo link");
        ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.schedule(7L,3L,9L,req));
        assertEquals(409,ex.getStatusCode().value());
        verify(interviews,never()).saveAndFlush(any());
    }

    @Test void cannotRescheduleCompletedInterview() {
        Application app=permitApplication();
        when(app.getApplicationId()).thenReturn(9L);
        InterviewSchedule row=mock(InterviewSchedule.class);
        when(row.getApplication()).thenReturn(app);
        when(row.getStatus()).thenReturn(InterviewSchedule.Status.COMPLETED);
        when(interviews.findById(51L)).thenReturn(Optional.of(row));
        var req=new InterviewRescheduleRequest(LocalDateTime.of(2027,8,2,12,0),"ONLINE","Demo link");
        ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.reschedule(7L,3L,9L,51L,req));
        assertEquals(409,ex.getStatusCode().value());
    }

    @Test void refusesOutcomeBeforeInterviewTime() {
        Application app=permitApplication();
        when(app.getApplicationId()).thenReturn(9L);
        InterviewSchedule row=mock(InterviewSchedule.class);
        when(row.getApplication()).thenReturn(app);
        when(row.getStatus()).thenReturn(InterviewSchedule.Status.SCHEDULED);
        when(row.getScheduledAt()).thenReturn(LocalDateTime.of(2027,8,2,12,0));
        when(interviews.findById(51L)).thenReturn(Optional.of(row));
        ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.recordOutcome(7L,3L,9L,51L,new InterviewOutcomeRequest("PASSED")));
        assertEquals(409,ex.getStatusCode().value());
    }
}
