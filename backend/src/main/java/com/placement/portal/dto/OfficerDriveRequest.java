package com.placement.portal.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record OfficerDriveRequest(@NotNull Long companyId,@NotBlank @Size(max=150) String driveTitle,
 @NotNull @FutureOrPresent LocalDate driveDate){}
