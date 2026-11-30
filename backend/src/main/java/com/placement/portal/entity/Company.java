package com.placement.portal.entity;
import jakarta.persistence.*;
@Entity @Table(name="companies")
public class Company {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="company_id") private Long companyId;
 @Column(name="company_name",nullable=false,length=150) private String companyName;
 @Column(name="industry",length=100) private String industry;
 @Column(name="website",length=255) private String website;
 @Column(name="description",columnDefinition="TEXT") private String description;
 protected Company() {}
 public Company(String name,String industry,String website,String description){this.companyName=name;this.industry=industry;this.website=website;this.description=description;}
 public Long getCompanyId(){return companyId;}
 public String getCompanyName(){return companyName;}
 public String getIndustry(){return industry;}
 public String getWebsite(){return website;}
 public String getDescription(){return description;}
}
