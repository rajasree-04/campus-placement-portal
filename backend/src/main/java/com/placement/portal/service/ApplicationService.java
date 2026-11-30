package com.placement.portal.service;

import com.placement.portal.dto.*;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApplicationService {
    private final StudentRepository students;
    private final JobRepository jobs;
    private final ApplicationRepository applications;
    private final RecruiterProfileRepository recruiters;
    private final Clock clock;
    @org.springframework.beans.factory.annotation.Autowired(required=false)
    private InterviewScheduleRepository interviewSchedules;

    @org.springframework.beans.factory.annotation.Autowired
    public ApplicationService(StudentRepository students, JobRepository jobs,
          ApplicationRepository applications, RecruiterProfileRepository recruiters) {
        this(students, jobs, applications, recruiters, Clock.systemDefaultZone());
    }
    // Injectable clock allows deterministic deadline tests.
    ApplicationService(StudentRepository students, JobRepository jobs,
          ApplicationRepository applications, RecruiterProfileRepository recruiters, Clock clock) {
        this.students=students; this.jobs=jobs; this.applications=applications;
        this.recruiters=recruiters; this.clock=clock;
    }

    private Student studentFor(Long userId) {
        return students.findByUser_UserId(userId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.CONFLICT, "Create an academic profile first"));
    }
    private Job jobFor(Long jobId) {
        return jobs.findById(jobId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }
    @Transactional(readOnly=true)
    public EligibilityResponse eligibility(Long userId, Long jobId) {
        Student student=studentFor(userId);
        Job job=jobFor(jobId);
        boolean applied=applications.existsByStudent_StudentIdAndJob_JobId(student.getStudentId(), jobId);
        String reason=eligibilityReason(student,job,applied);
        return new EligibilityResponse(jobId, reason==null, reason==null ? "Eligible to apply" : reason,
            student.getCgpa(), job.getMinimumCgpa(), applied);
    }
    private String eligibilityReason(Student student, Job job, boolean applied) {
        if (applied) return "Already applied to this job";
        if (job.getStatus()!=Job.Status.OPEN) return "Job is closed";
        if (job.getApplicationDeadline().isBefore(LocalDate.now(clock))) return "Application deadline has passed";
        if (student.getCgpa().compareTo(job.getMinimumCgpa())<0) return "CGPA is below the minimum requirement";
        return null;
    }

    @Transactional
    public ApplicationResponse apply(Long userId, Long jobId) {
        Student student=studentFor(userId);
        Job job=jobFor(jobId);
        boolean applied=applications.existsByStudent_StudentIdAndJob_JobId(student.getStudentId(),jobId);
        String reason=eligibilityReason(student,job,applied);
        if(reason!=null) throw new ResponseStatusException(HttpStatus.CONFLICT, reason);
        try {
            return response(applications.saveAndFlush(new Application(student,job)));
        } catch(DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already applied to this job", ex);
        }
    }

    @Transactional(readOnly=true)
    public List<ApplicationResponse> myApplications(Long userId) {
        Student student=studentFor(userId);
        return applications.findByStudent_StudentIdOrderByApplicationIdDesc(student.getStudentId())
            .stream().map(this::response).toList();
    }

    private Long companyFor(Long userId) {
        return recruiters.findByUser_UserId(userId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.FORBIDDEN, "Recruiter association required"))
            .getCompany().getCompanyId();
    }
    private Job ownedJob(Long userId, Long jobId) {
        Long companyId=companyFor(userId);
        Job job=jobFor(jobId);
        if(!job.getCompany().getCompanyId().equals(companyId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found");
        return job;
    }
    @Transactional(readOnly=true)
    public List<ApplicationResponse> jobApplications(Long userId, Long jobId) {
        ownedJob(userId, jobId);
        return applications.findByJob_JobIdOrderByApplicationIdAsc(jobId)
            .stream().map(this::response).toList();
    }
    @Transactional
    public ApplicationResponse updateStatus(Long userId, Long jobId, Long applicationId, String raw) {
        ownedJob(userId, jobId);
        Application app=applications.findById(applicationId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        if(!app.getJob().getJobId().equals(jobId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found");
        Application.Status next;
        try { next=Application.Status.valueOf(raw.trim().toUpperCase(Locale.ROOT)); }
        catch(RuntimeException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid application status"); }
        Application.Status current=app.getStatus();
        boolean allowed=(current==Application.Status.APPLIED &&
                  (next==Application.Status.SHORTLISTED || next==Application.Status.REJECTED)) ||
                (current==Application.Status.SHORTLISTED &&
                  (next==Application.Status.SELECTED || next==Application.Status.REJECTED));
        if(!allowed) throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Invalid status transition: "+current+" to "+next);
        if(next==Application.Status.SELECTED && interviewSchedules!=null) {
            var rounds=interviewSchedules.findByApplication_ApplicationIdOrderByRoundNumberAsc(applicationId);
            if(rounds.isEmpty() || rounds.stream().anyMatch(r -> r.getStatus()!=InterviewSchedule.Status.COMPLETED || r.getOutcome()!=InterviewSchedule.Outcome.PASSED))
                throw new ResponseStatusException(HttpStatus.CONFLICT,"All scheduled rounds must be completed and passed before selection");
        }
        app.setStatus(next);
        return response(applications.saveAndFlush(app));
    }
    private ApplicationResponse response(Application app) {
        return new ApplicationResponse(app.getApplicationId(),app.getJob().getJobId(),
            app.getJob().getJobTitle(),app.getJob().getCompany().getCompanyName(),
            app.getStatus().name(),app.getAppliedAt(),app.getStudent().getRollNumber(),
            app.getStudent().getCgpa());
    }
}
