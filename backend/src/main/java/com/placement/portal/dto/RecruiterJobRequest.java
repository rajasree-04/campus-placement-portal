package com.placement.portal.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RecruiterJobRequest(
    @NotBlank @Size(max=150) String jobTitle,
    @Size(max=65000) String jobDescription,
    @NotNull @DecimalMin("0.00") @DecimalMax("10.00") @Digits(integer=2, fraction=2) BigDecimal minimumCgpa,
    @DecimalMin("0.00") @Digits(integer=8, fraction=2) BigDecimal salaryLpa,
    @NotNull @FutureOrPresent LocalDate applicationDeadline,
    @NotNull String status
) {}
