package com.placement.portal.dto;
import jakarta.validation.constraints.*;
public record OfficerCompanyRequest(@NotBlank @Size(max=150) String companyName,
 @Size(max=100) String industry,@Size(max=255) String website,@Size(max=10000) String description){}
