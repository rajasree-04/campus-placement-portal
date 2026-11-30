package com.placement.portal.dto;

import java.time.Instant;
import java.math.BigDecimal;

public record ApplicationResponse(Long applicationId, Long jobId, String jobTitle,
                                  String companyName, String status, Instant appliedAt,
                                  String studentRollNumber, BigDecimal studentCgpa) {}
