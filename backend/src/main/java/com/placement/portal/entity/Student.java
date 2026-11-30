package com.placement.portal.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "roll_number", nullable = false, unique = true, length = 30)
    private String rollNumber;

    @Column(name = "branch", nullable = false, length = 50)
    private String branch;

    @Column(name = "cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear;

    @Column(name = "resume_url", length = 500)
    private String resumeUrl;

    protected Student() { }

    public Student(User user, String rollNumber, String branch,
                   BigDecimal cgpa, Integer graduationYear) {
        this.user = user;
        update(rollNumber, branch, cgpa, graduationYear);
    }

    public void update(String rollNumber, String branch,
                       BigDecimal cgpa, Integer graduationYear) {
        this.rollNumber = rollNumber;
        this.branch = branch;
        this.cgpa = cgpa;
        this.graduationYear = graduationYear;
    }

    public Long getStudentId() { return studentId; }
    public User getUser() { return user; }
    public String getRollNumber() { return rollNumber; }
    public String getBranch() { return branch; }
    public BigDecimal getCgpa() { return cgpa; }
    public Integer getGraduationYear() { return graduationYear; }
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String storedName) { this.resumeUrl = storedName; }
}
