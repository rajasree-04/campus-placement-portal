package com.placement.portal.dto;
import jakarta.validation.constraints.*;
public record OfficerRecruiterRequest(@NotNull Long companyId,@NotBlank @Size(max=100) String fullName,
 @NotBlank @Email @Size(max=150) String email,@NotBlank @Size(min=12,max=72) String temporaryPassword){}
