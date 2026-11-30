package com.placement.portal.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "applications", uniqueConstraints = @UniqueConstraint(name="uq_student_job", columnNames={"student_id","job_id"}))
public class Application {
    public enum Status { APPLIED, SHORTLISTED, REJECTED, SELECTED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="application_id") private Long applicationId;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="job_id", nullable=false)
    private Job job;
    @Enumerated(EnumType.STRING) @Column(name="status", nullable=false)
    private Status status;
    @Column(name="applied_at", insertable=false, updatable=false)
    private Instant appliedAt;
    protected Application() { }
    public Application(Student student, Job job) {
        this.student=student; this.job=job; this.status=Status.APPLIED;
    }
    public void setStatus(Status status) { this.status=status; }
    public Long getApplicationId() { return applicationId; }
    public Student getStudent() { return student; }
    public Job getJob() { return job; }
    public Status getStatus() { return status; }
    public Instant getAppliedAt() { return appliedAt; }
}
