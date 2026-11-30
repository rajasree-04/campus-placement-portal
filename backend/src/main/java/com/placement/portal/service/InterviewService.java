package com.placement.portal.service;
import com.placement.portal.dto.*;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class InterviewService {

    private final InterviewScheduleRepository interviews;
    private final ApplicationRepository applications;
    private final RecruiterProfileRepository recruiters;
    private final Clock clock;

    @Autowired
    public InterviewService(
            InterviewScheduleRepository interviews,
            ApplicationRepository applications,
            RecruiterProfileRepository recruiters) {

        this(interviews, applications, recruiters, Clock.systemUTC());
    }
 InterviewService(InterviewScheduleRepository interviews,ApplicationRepository applications,RecruiterProfileRepository recruiters,Clock clock){
  this.interviews=interviews;this.applications=applications;this.recruiters=recruiters;this.clock=clock;
 }
 private Application ownedApplication(Long recruiterUserId,Long jobId,Long applicationId){
  Long companyId=recruiters.findByUser_UserId(recruiterUserId)
   .orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"Recruiter association required"))
   .getCompany().getCompanyId();
  Application a=applications.findById(applicationId)
   .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found"));
  if(!a.getJob().getJobId().equals(jobId) || !a.getJob().getCompany().getCompanyId().equals(companyId))
   throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found");
  return a;
 }
 private InterviewSchedule ownedInterview(Long recruiterId,Long jobId,Long appId,Long interviewId){
  ownedApplication(recruiterId,jobId,appId);
  InterviewSchedule row=interviews.findById(interviewId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Interview not found"));
  if(!row.getApplication().getApplicationId().equals(appId))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Interview not found");
  return row;
 }
 @Transactional
 public InterviewResponse schedule(Long recruiterId,Long jobId,Long applicationId,InterviewRequest request){
  Application app=ownedApplication(recruiterId,jobId,applicationId);
  if(app.getStatus()!=Application.Status.SHORTLISTED)
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Only shortlisted applications can be scheduled");
  var previous=interviews.findByApplication_ApplicationIdOrderByRoundNumberAsc(applicationId);
  if(!previous.isEmpty()) {
   InterviewSchedule last=previous.get(previous.size()-1);
   if(last.getStatus()!=InterviewSchedule.Status.COMPLETED || last.getOutcome()!=InterviewSchedule.Outcome.PASSED)
    throw new ResponseStatusException(HttpStatus.CONFLICT,"Previous round must be completed and passed");
  }
  if(!request.scheduledAt().isAfter(LocalDateTime.now(clock)))
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Interview time must be in the future (UTC)");
  InterviewSchedule.Mode mode=parseMode(request.mode());
  int roundNumber=previous.isEmpty()?1:previous.get(previous.size()-1).getRoundNumber()+1;
  try{
   return response(interviews.saveAndFlush(new InterviewSchedule(app,roundNumber,request.roundName().trim(),request.scheduledAt(),mode,request.meetingDetails().trim())));
  } catch(DataIntegrityViolationException ex){
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Concurrent round creation; refresh and retry",ex);
  }
 }
 @Transactional(readOnly=true)
 public List<InterviewResponse> recruiterInterviews(Long recruiterId,Long jobId,Long applicationId){
  ownedApplication(recruiterId,jobId,applicationId);
  return interviews.findByApplication_ApplicationIdOrderByRoundNumberAsc(applicationId).stream().map(this::response).toList();
 }
 @Transactional(readOnly=true)
 public List<InterviewResponse> studentInterviews(Long studentUserId){
  return interviews.findByApplication_Student_User_UserIdOrderByScheduledAtAsc(studentUserId).stream().map(this::response).toList();
 }
 @Transactional
 public InterviewResponse reschedule(Long recruiterId,Long jobId,Long appId,Long interviewId,InterviewRescheduleRequest req){
  InterviewSchedule interview=ownedInterview(recruiterId,jobId,appId,interviewId);
  if(interview.getStatus()!=InterviewSchedule.Status.SCHEDULED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only scheduled rounds can be rescheduled");
  if(!req.scheduledAt().isAfter(LocalDateTime.now(clock)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New time must be in the future (UTC)");
  interview.reschedule(req.scheduledAt(),parseMode(req.mode()),req.meetingDetails().trim());
  return response(interviews.saveAndFlush(interview));
 }
 @Transactional
 public InterviewResponse recordOutcome(Long recruiterId,Long jobId,Long appId,Long interviewId,InterviewOutcomeRequest req){
  InterviewSchedule interview=ownedInterview(recruiterId,jobId,appId,interviewId);
  if(interview.getStatus()!=InterviewSchedule.Status.SCHEDULED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Round is not scheduled");
  if(interview.getScheduledAt().isAfter(LocalDateTime.now(clock)))throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot record an outcome before the scheduled time");
  InterviewSchedule.Outcome outcome;
  try{outcome=InterviewSchedule.Outcome.valueOf(req.outcome().trim().toUpperCase(Locale.ROOT));}
  catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Outcome must be PASSED or FAILED");}
  if(outcome==InterviewSchedule.Outcome.PENDING)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Outcome must be PASSED or FAILED");
  interview.complete(outcome);
  return response(interviews.saveAndFlush(interview));
 }
 @Transactional
 public InterviewResponse cancel(Long recruiterId,Long jobId,Long appId,Long interviewId){
  InterviewSchedule interview=ownedInterview(recruiterId,jobId,appId,interviewId);
  if(interview.getStatus()!=InterviewSchedule.Status.SCHEDULED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only scheduled rounds can be cancelled");
  interview.cancel();return response(interviews.saveAndFlush(interview));
 }
 public static InterviewSchedule.Mode parseMode(String raw){
  try{return InterviewSchedule.Mode.valueOf(raw.toUpperCase(Locale.ROOT));}
  catch(RuntimeException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Mode must be ONLINE or IN_PERSON");}
 }
 private InterviewResponse response(InterviewSchedule s){
  Application a=s.getApplication();
  return new InterviewResponse(s.getInterviewId(),a.getApplicationId(),a.getJob().getJobId(),a.getJob().getJobTitle(),
    a.getStudent().getRollNumber(),s.getRoundNumber(),s.getRoundName(),s.getScheduledAt(),s.getMode().name(),s.getMeetingDetails(),s.getStatus().name(),s.getOutcome().name());
 }
}