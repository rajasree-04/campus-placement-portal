package com.placement.portal.service;

import com.placement.portal.dto.RecruiterJobRequest;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecruiterJobServiceTest {
    @Test
    void cannotEditAnotherCompanysJob() {
        RecruiterProfileRepository recruiters = mock(RecruiterProfileRepository.class);
        JobRepository jobs = mock(JobRepository.class);
        User recruiter = new User("Recruiter", "r@example.test", "hash", User.Role.RECRUITER);
        Company ownCompany = mock(Company.class);
        Company otherCompany = mock(Company.class);
        when(ownCompany.getCompanyId()).thenReturn(10L);
        when(otherCompany.getCompanyId()).thenReturn(20L);
        when(recruiters.findByUser_UserId(7L)).thenReturn(Optional.of(new RecruiterProfile(recruiter, ownCompany)));
        Job foreignJob = mock(Job.class);
        when(foreignJob.getCompany()).thenReturn(otherCompany);
        when(jobs.findById(99L)).thenReturn(Optional.of(foreignJob));
        RecruiterJobService service = new RecruiterJobService(recruiters, jobs);
        RecruiterJobRequest request = new RecruiterJobRequest("Engineer", "Description",
            new BigDecimal("7.5"), new BigDecimal("8"), LocalDate.now().plusDays(30), "OPEN");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
            () -> service.update(7L, 99L, request));
        assertEquals(404, ex.getStatusCode().value());
        verify(jobs, never()).saveAndFlush(any());
    }
}
