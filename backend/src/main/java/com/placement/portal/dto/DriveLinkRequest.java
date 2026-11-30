package com.placement.portal.dto;
import jakarta.validation.constraints.NotNull;
public record DriveLinkRequest(@NotNull Long jobId) {}
