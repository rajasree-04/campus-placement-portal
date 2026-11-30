package com.placement.portal.service;
import com.placement.portal.dto.*;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class OfficerManagementService {
 private final CompanyRepository companies;
 private final UserRepository users;
 private final RecruiterProfileRepository recruiters;
 private final PlacementDriveRepository drives;
 private final PasswordEncoder encoder;
 public OfficerManagementService(CompanyRepository companies,UserRepository users,RecruiterProfileRepository recruiters,PlacementDriveRepository drives,PasswordEncoder encoder){
  this.companies=companies;this.users=users;this.recruiters=recruiters;this.drives=drives;this.encoder=encoder;
 }
 @Transactional(readOnly=true)
 public List<OfficerCompanyResponse> companies(){return companies.findAll().stream().map(this::companyResponse).toList();}
 @Transactional
 public OfficerCompanyResponse createCompany(OfficerCompanyRequest req){
  Company created=companies.saveAndFlush(new Company(req.companyName().trim(),trim(req.industry()),trim(req.website()),trim(req.description())));
  return companyResponse(created);
 }
 @Transactional
 public OfficerRecruiterResponse createRecruiter(OfficerRecruiterRequest req){
  if(req.temporaryPassword().getBytes(StandardCharsets.UTF_8).length > 72)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must be no more than 72 UTF-8 bytes");
  Company company=company(req.companyId());
  String email=req.email().trim().toLowerCase(Locale.ROOT);
  if(users.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
  User created;
  try {created=users.saveAndFlush(new User(req.fullName().trim(),email,encoder.encode(req.temporaryPassword()),User.Role.RECRUITER));
   recruiters.saveAndFlush(new RecruiterProfile(created,company));
  } catch(DataIntegrityViolationException e) {throw new ResponseStatusException(HttpStatus.CONFLICT,"Account could not be created",e);}
  return new OfficerRecruiterResponse(created.getUserId(),company.getCompanyId(),created.getFullName(),created.getEmail(),created.getRole().name());
 }
 @Transactional(readOnly=true)
 public List<OfficerDriveResponse> drives(){return drives.findAllByOrderByDriveDateAsc().stream().map(this::driveResponse).toList();}
 @Transactional
 public OfficerDriveResponse createDrive(OfficerDriveRequest req){
  PlacementDrive drive=drives.saveAndFlush(new PlacementDrive(company(req.companyId()),req.driveTitle().trim(),req.driveDate()));
  return driveResponse(drive);
 }
 @Transactional
 public OfficerDriveResponse updateDriveStatus(Long id,OfficerDriveStatusRequest req){
  PlacementDrive drive=drives.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Drive not found"));
  PlacementDrive.Status next;
  try {next=PlacementDrive.Status.valueOf(req.status().trim().toUpperCase(Locale.ROOT));}
  catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid drive status");}
  PlacementDrive.Status current=drive.getStatus();
  boolean allowed=(current==PlacementDrive.Status.PLANNED && (next==PlacementDrive.Status.ACTIVE || next==PlacementDrive.Status.CANCELLED))
    || (current==PlacementDrive.Status.ACTIVE && (next==PlacementDrive.Status.COMPLETED || next==PlacementDrive.Status.CANCELLED));
  if(!allowed)throw new ResponseStatusException(HttpStatus.CONFLICT,"Drive status transition not permitted");
  drive.setStatus(next);return driveResponse(drives.saveAndFlush(drive));
 }
 private Company company(Long id){return companies.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Company not found"));}
 private String trim(String v){return v==null?null:v.trim();}
 private OfficerCompanyResponse companyResponse(Company c){return new OfficerCompanyResponse(c.getCompanyId(),c.getCompanyName(),c.getIndustry(),c.getWebsite(),c.getDescription());}
 private OfficerDriveResponse driveResponse(PlacementDrive d){return new OfficerDriveResponse(d.getDriveId(),d.getCompany().getCompanyId(),d.getCompany().getCompanyName(),d.getDriveTitle(),d.getDriveDate(),d.getStatus().name());}
}
