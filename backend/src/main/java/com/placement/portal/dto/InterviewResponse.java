package com.placement.portal.dto;
import java.time.LocalDateTime;
public record InterviewResponse(Long interviewId,Long applicationId,Long jobId,String jobTitle,
 String studentRollNumber,Integer roundNumber,String roundName,LocalDateTime scheduledAt,String mode,
 String meetingDetails,String status,String outcome) {}
