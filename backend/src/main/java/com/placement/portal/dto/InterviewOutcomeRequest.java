package com.placement.portal.dto;
import jakarta.validation.constraints.*;
public record InterviewOutcomeRequest(@NotBlank String outcome) {}
