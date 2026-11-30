package com.placement.portal.dto;
import jakarta.validation.constraints.NotBlank;
public record OfficerDriveStatusRequest(@NotBlank String status){}
