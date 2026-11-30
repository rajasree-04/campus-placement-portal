package com.placement.portal.dto;
import java.time.LocalDate;
public record OfficerDriveResponse(Long driveId,Long companyId,String companyName,String driveTitle,
 LocalDate driveDate,String status){}
