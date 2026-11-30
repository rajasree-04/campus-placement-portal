package com.placement.portal.controller;
import com.placement.portal.dto.*;
import com.placement.portal.service.InterviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RestController
public class InterviewController {
 private final InterviewService service;
 public InterviewController(InterviewService service){this.service=service;}
 @PostMapping("/api/recruiter/jobs/{jobId}/applications/{applicationId}/interviews")
 public ResponseEntity<InterviewResponse> schedule(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId,@PathVariable Long applicationId,@Valid @RequestBody InterviewRequest req){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.schedule(Long.valueOf(jwt.getSubject()),jobId,applicationId,req));
 }
 @GetMapping("/api/recruiter/jobs/{jobId}/applications/{applicationId}/interviews")
 public List<InterviewResponse> recruiterInterviews(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId,@PathVariable Long applicationId){
  return service.recruiterInterviews(Long.valueOf(jwt.getSubject()),jobId,applicationId);
 }
 @PutMapping("/api/recruiter/jobs/{jobId}/applications/{applicationId}/interviews/{interviewId}")
 public InterviewResponse reschedule(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId,@PathVariable Long applicationId,@PathVariable Long interviewId,@Valid @RequestBody InterviewRescheduleRequest req){
  return service.reschedule(Long.valueOf(jwt.getSubject()),jobId,applicationId,interviewId,req);
 }
 @PatchMapping("/api/recruiter/jobs/{jobId}/applications/{applicationId}/interviews/{interviewId}/outcome")
 public InterviewResponse outcome(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId,@PathVariable Long applicationId,@PathVariable Long interviewId,@Valid @RequestBody InterviewOutcomeRequest req){
  return service.recordOutcome(Long.valueOf(jwt.getSubject()),jobId,applicationId,interviewId,req);
 }
 @PatchMapping("/api/recruiter/jobs/{jobId}/applications/{applicationId}/interviews/{interviewId}/cancel")
 public InterviewResponse cancel(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId,@PathVariable Long applicationId,@PathVariable Long interviewId){
  return service.cancel(Long.valueOf(jwt.getSubject()),jobId,applicationId,interviewId);
 }
 @GetMapping("/api/students/me/interviews")
 public List<InterviewResponse> myInterviews(@AuthenticationPrincipal Jwt jwt){
  return service.studentInterviews(Long.valueOf(jwt.getSubject()));
 }
}
