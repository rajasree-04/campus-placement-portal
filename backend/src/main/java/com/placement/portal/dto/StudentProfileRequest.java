package com.placement.portal.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record StudentProfileRequest(
    @NotBlank @Size(max = 30) String rollNumber,
    @NotBlank @Size(max = 50) String branch,
    @NotNull @DecimalMin("0.00") @DecimalMax("10.00") @Digits(integer = 2, fraction = 2) BigDecimal cgpa,
    @NotNull @Min(2020) @Max(2100) Integer graduationYear
) { }
