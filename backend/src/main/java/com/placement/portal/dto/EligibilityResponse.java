package com.placement.portal.dto;

import java.math.BigDecimal;

public record EligibilityResponse(Long jobId, boolean eligible, String reason,
                                  BigDecimal studentCgpa, BigDecimal requiredCgpa,
                                  boolean alreadyApplied) {}
