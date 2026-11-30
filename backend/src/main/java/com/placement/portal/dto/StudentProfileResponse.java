package com.placement.portal.dto;

import java.math.BigDecimal;

public record StudentProfileResponse(
    Long studentId,
    Long userId,
    String fullName,
    String email,
    String rollNumber,
    String branch,
    BigDecimal cgpa,
    Integer graduationYear,
    String resumeUrl
) { }
