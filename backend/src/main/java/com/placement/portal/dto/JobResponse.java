package com.placement.portal.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record JobResponse(
    Long jobId,
    String companyName,
    String jobTitle,
    BigDecimal minimumCgpa,
    BigDecimal salaryLpa,
    LocalDate applicationDeadline,
    String status
) {}
