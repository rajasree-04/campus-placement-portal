package com.placement.portal.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name="interview_schedules",uniqueConstraints=@UniqueConstraint(name="uq_interview_application_round",columnNames={"application_id","round_number"}))
public class InterviewSchedule {
 public enum Mode { ONLINE, IN_PERSON }
 public enum Status { SCHEDULED, COMPLETED, CANCELLED }
 public enum Outcome { PENDING, PASSED, FAILED }
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="interview_id") private Long interviewId;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="application_id",nullable=false) private Application application;
 @Column(name="round_number",nullable=false) private Integer roundNumber;
 @Column(name="round_name",nullable=false,length=100) private String roundName;
 @Column(name="scheduled_at",nullable=false) private LocalDateTime scheduledAt;
 @Enumerated(EnumType.STRING) @Column(name="mode",nullable=false) private Mode mode;
 @Column(name="meeting_details",nullable=false,length=500) private String meetingDetails;
 @Enumerated(EnumType.STRING) @Column(name="status",nullable=false) private Status status;
 @Enumerated(EnumType.STRING) @Column(name="outcome",nullable=false) private Outcome outcome;
 protected InterviewSchedule(){}
 public InterviewSchedule(Application application,int roundNumber,String name,LocalDateTime time,Mode mode,String details){
  this.application=application;this.roundNumber=roundNumber;this.roundName=name;this.scheduledAt=time;this.mode=mode;this.meetingDetails=details;
  this.status=Status.SCHEDULED;this.outcome=Outcome.PENDING;
 }
 public void reschedule(LocalDateTime time,Mode mode,String details){this.scheduledAt=time;this.mode=mode;this.meetingDetails=details;}
 public void complete(Outcome outcome){this.status=Status.COMPLETED;this.outcome=outcome;}
 public void cancel(){this.status=Status.CANCELLED;this.outcome=Outcome.PENDING;}
 public Long getInterviewId(){return interviewId;}
 public Application getApplication(){return application;}
 public Integer getRoundNumber(){return roundNumber;}
 public String getRoundName(){return roundName;}
 public LocalDateTime getScheduledAt(){return scheduledAt;}
 public Mode getMode(){return mode;}
 public String getMeetingDetails(){return meetingDetails;}
 public Status getStatus(){return status;}
 public Outcome getOutcome(){return outcome;}
}
