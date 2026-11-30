package com.placement.portal.service;

import com.placement.portal.dto.EligibilityResponse;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApplicationServiceTest {
    StudentRepository students=mock(StudentRepository.class);
    JobRepository jobs=mock(JobRepository.class);
    ApplicationRepository applications=mock(ApplicationRepository.class);
    RecruiterProfileRepository recruiters=mock(RecruiterProfileRepository.class);
    Clock fixed=Clock.fixed(Instant.parse("2026-11-27T00:00:00Z"),ZoneOffset.UTC);
    ApplicationService service=new ApplicationService(students,jobs,applications,recruiters,fixed);

    @Test void cgpaBelowRequirementIsIneligible() {
        Student student=mock(Student.class);
        Company company=mock(Company.class);
        Job job=new Job(company,"Engineer","Java",new BigDecimal("8.00"),
            new BigDecimal("8.00"),LocalDate.of(2027,8,30),Job.Status.OPEN);
        when(students.findByUser_UserId(7L)).thenReturn(Optional.of(student));
        when(student.getStudentId()).thenReturn(4L);
        when(student.getCgpa()).thenReturn(new BigDecimal("7.50"));
        when(jobs.findById(5L)).thenReturn(Optional.of(job));
        EligibilityResponse result=service.eligibility(7L,5L);
        assertFalse(result.eligible());
        assertEquals("CGPA is below the minimum requirement",result.reason());
    }

    @Test void duplicateApplicationIsRejectedBeforeSaving() {
        Student student=mock(Student.class);
        Company company=mock(Company.class);
        Job job=new Job(company,"Engineer","Java",new BigDecimal("7.00"),
            new BigDecimal("8.00"),LocalDate.of(2027,8,30),Job.Status.OPEN);
        when(students.findByUser_UserId(7L)).thenReturn(Optional.of(student));
        when(student.getStudentId()).thenReturn(4L);
        when(student.getCgpa()).thenReturn(new BigDecimal("9.00"));
        when(jobs.findById(5L)).thenReturn(Optional.of(job));
        when(applications.existsByStudent_StudentIdAndJob_JobId(4L,5L)).thenReturn(true);
        ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.apply(7L,5L));
        assertEquals(409,ex.getStatusCode().value());
        verify(applications,never()).saveAndFlush(any());
    }
}
