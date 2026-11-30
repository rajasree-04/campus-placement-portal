package com.placement.portal.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public record ApplyRequest(@NotNull @Positive Long jobId) {}
