package com.placement.portal.service;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
class DriveJobLinkServiceTest {
 @Test void refusesDifferentCompany(){
  PlacementDriveRepository drives=mock(PlacementDriveRepository.class);
  JobRepository jobs=mock(JobRepository.class);
  Company first=mock(Company.class), second=mock(Company.class);
  PlacementDrive drive=mock(PlacementDrive.class);
  Job job=mock(Job.class);
  when(first.getCompanyId()).thenReturn(1L);when(second.getCompanyId()).thenReturn(2L);
  when(drive.getCompany()).thenReturn(first);when(job.getCompany()).thenReturn(second);
  when(drives.findById(10L)).thenReturn(Optional.of(drive));
  when(jobs.findById(20L)).thenReturn(Optional.of(job));
  var service=new DriveJobLinkService(drives,jobs);
  ResponseStatusException error=assertThrows(ResponseStatusException.class,()->service.link(10L,20L));
  assertEquals(409,error.getStatusCode().value());
  verify(jobs,never()).saveAndFlush(any());
 }
}
