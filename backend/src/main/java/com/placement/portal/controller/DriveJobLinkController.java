package com.placement.portal.controller;
import com.placement.portal.dto.*;
import com.placement.portal.service.DriveJobLinkService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/officer/drives/{driveId}/jobs")
public class DriveJobLinkController {
 private final DriveJobLinkService service;
 public DriveJobLinkController(DriveJobLinkService service){this.service=service;}
 @PostMapping public ResponseEntity<DriveJobResponse> link(@PathVariable Long driveId,@Valid @RequestBody DriveLinkRequest request){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.link(driveId,request.jobId()));
 }
 @GetMapping public List<DriveJobResponse> jobs(@PathVariable Long driveId){return service.list(driveId);}
}
