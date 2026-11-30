package com.placement.portal.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public record InterviewRescheduleRequest(@NotNull LocalDateTime scheduledAt,@NotBlank String mode,@NotBlank @Size(max=500) String meetingDetails) {}
