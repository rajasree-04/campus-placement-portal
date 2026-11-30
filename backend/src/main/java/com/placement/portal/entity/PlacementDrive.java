package com.placement.portal.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="placement_drives")
public class PlacementDrive {
 public enum Status { PLANNED, ACTIVE, COMPLETED, CANCELLED }
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="drive_id") private Long driveId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="company_id",nullable=false) private Company company;
 @Column(name="drive_title",nullable=false,length=150) private String driveTitle;
 @Column(name="drive_date",nullable=false) private LocalDate driveDate;
 @Enumerated(EnumType.STRING) @Column(name="status",nullable=false) private Status status;
 protected PlacementDrive(){}
 public PlacementDrive(Company company,String title,LocalDate date){this.company=company;driveTitle=title;driveDate=date;status=Status.PLANNED;}
 public void setStatus(Status status){this.status=status;}
 public Long getDriveId(){return driveId;}
 public Company getCompany(){return company;}
 public String getDriveTitle(){return driveTitle;}
 public LocalDate getDriveDate(){return driveDate;}
 public Status getStatus(){return status;}
}
