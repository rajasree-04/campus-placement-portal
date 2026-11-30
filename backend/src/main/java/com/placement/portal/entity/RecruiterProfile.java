package com.placement.portal.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recruiter_profiles")
public class RecruiterProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recruiter_id")
    private Long recruiterId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    protected RecruiterProfile() {}
    public RecruiterProfile(User user, Company company) {
        this.user = user;
        this.company = company;
    }
    public Long getRecruiterId() { return recruiterId; }
    public User getUser() { return user; }
    public Company getCompany() { return company; }
}
