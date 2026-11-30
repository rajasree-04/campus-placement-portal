package com.placement.portal.service;
import com.placement.portal.dto.*;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
class OfficerManagementServiceTest {
 @Test void cannotProvisionRecruiterForMissingCompany(){
  CompanyRepository c=mock(CompanyRepository.class);
  OfficerManagementService service=new OfficerManagementService(c,mock(UserRepository.class),mock(RecruiterProfileRepository.class),mock(PlacementDriveRepository.class),mock(PasswordEncoder.class));
  when(c.findById(999L)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.createRecruiter(new OfficerRecruiterRequest(999L,"Recruiter","recruiter@example.test","temporarypassword123")));
  assertEquals(404,ex.getStatusCode().value());
 }
 @Test void unknownDriveCannotBeModified(){
  PlacementDriveRepository drives=mock(PlacementDriveRepository.class);
  OfficerManagementService service=new OfficerManagementService(mock(CompanyRepository.class),mock(UserRepository.class),mock(RecruiterProfileRepository.class),drives,mock(PasswordEncoder.class));
  when(drives.findById(300L)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.updateDriveStatus(300L,new OfficerDriveStatusRequest("ACTIVE")));
  assertEquals(404,ex.getStatusCode().value());
 }
 @Test void recruiterCreationRejectsOversizedUtf8Password(){
  CompanyRepository companies=mock(CompanyRepository.class);
  UserRepository users=mock(UserRepository.class);
  PasswordEncoder encoder=mock(PasswordEncoder.class);
  OfficerManagementService service=new OfficerManagementService(companies,users,mock(RecruiterProfileRepository.class),mock(PlacementDriveRepository.class),encoder);
  String oversized="🔐".repeat(19);
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.createRecruiter(new OfficerRecruiterRequest(1L,"Recruiter","recruiter@example.test",oversized)));
  assertEquals(400,ex.getStatusCode().value());
  verifyNoInteractions(companies,users,encoder);
 }
}

