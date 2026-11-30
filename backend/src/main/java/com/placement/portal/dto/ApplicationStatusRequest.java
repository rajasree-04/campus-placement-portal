package com.placement.portal.dto;
import jakarta.validation.constraints.NotNull;
public record ApplicationStatusRequest(@NotNull String status) {}
