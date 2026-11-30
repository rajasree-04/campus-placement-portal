package com.placement.portal.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public record InterviewRequest(
 @NotBlank @Size(max=100) String roundName,
 @NotNull LocalDateTime scheduledAt,
 @NotNull String mode,
 @NotBlank @Size(max=500) String meetingDetails
) {}
