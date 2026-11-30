package com.placement.portal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "jobs")
public class Job {
    public enum Status { OPEN, CLOSED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long jobId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drive_id")
    private PlacementDrive drive;

    @Column(name = "job_title", nullable = false)
    private String jobTitle;

    @Column(name = "job_description")
    private String jobDescription;

    @Column(name = "minimum_cgpa", nullable = false)
    private BigDecimal minimumCgpa;

    @Column(name = "salary_lpa")
    private BigDecimal salaryLpa;

    @Column(name = "application_deadline", nullable = false)
    private LocalDate applicationDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    protected Job() {} // JPA requires a no-argument constructor.

    public Job(Company company, String jobTitle, String jobDescription,
            BigDecimal minimumCgpa, BigDecimal salaryLpa,
            LocalDate applicationDeadline, Status status) {
        this.company = company;
        update(jobTitle, jobDescription, minimumCgpa, salaryLpa, applicationDeadline, status);
    }

    public void update(String jobTitle, String jobDescription, BigDecimal minimumCgpa,
            BigDecimal salaryLpa, LocalDate applicationDeadline, Status status) {
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.minimumCgpa = minimumCgpa;
        this.salaryLpa = salaryLpa;
        this.applicationDeadline = applicationDeadline;
        this.status = status;
    }

    public PlacementDrive getDrive() { return drive; }
    public void setDrive(PlacementDrive drive) { this.drive = drive; }
    public Long getJobId() { return jobId; }
    public Company getCompany() { return company; }
    public String getJobTitle() { return jobTitle; }
    public String getJobDescription() { return jobDescription; }
    public BigDecimal getMinimumCgpa() { return minimumCgpa; }
    public BigDecimal getSalaryLpa() { return salaryLpa; }
    public LocalDate getApplicationDeadline() { return applicationDeadline; }
    public Status getStatus() { return status; }
}
