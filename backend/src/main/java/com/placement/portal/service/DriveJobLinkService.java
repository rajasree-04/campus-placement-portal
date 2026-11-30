package com.placement.portal.service;
import com.placement.portal.dto.DriveJobResponse;
import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class DriveJobLinkService {
 private final PlacementDriveRepository drives;
 private final JobRepository jobs;
 public DriveJobLinkService(PlacementDriveRepository drives,JobRepository jobs){this.drives=drives;this.jobs=jobs;}
 @Transactional
 public DriveJobResponse link(Long driveId,Long jobId){
  PlacementDrive drive=drives.findById(driveId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Drive not found"));
  Job job=jobs.findById(jobId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found"));
  if(!drive.getCompany().getCompanyId().equals(job.getCompany().getCompanyId()))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Job and drive must belong to the same company");
  if(drive.getStatus()==PlacementDrive.Status.CANCELLED || drive.getStatus()==PlacementDrive.Status.COMPLETED)
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot link jobs to a closed drive");
  if(job.getDrive()!=null && !job.getDrive().getDriveId().equals(driveId))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Job already linked to another drive");
  job.setDrive(drive);
  jobs.saveAndFlush(job);
  return new DriveJobResponse(driveId,jobId,job.getJobTitle(),job.getCompany().getCompanyName());
 }
 @Transactional(readOnly=true)
 public List<DriveJobResponse> list(Long driveId){
  if(!drives.existsById(driveId))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Drive not found");
  return jobs.findByDrive_DriveIdOrderByJobIdAsc(driveId).stream()
   .map(j->new DriveJobResponse(driveId,j.getJobId(),j.getJobTitle(),j.getCompany().getCompanyName())).toList();
 }
}
