package com.placement.portal.controller;
import com.placement.portal.dto.*;
import com.placement.portal.service.OfficerManagementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/officer")
public class OfficerManagementController {
 private final OfficerManagementService service;
 public OfficerManagementController(OfficerManagementService service){this.service=service;}
 @GetMapping("/companies") public List<OfficerCompanyResponse> companies(){return service.companies();}
 @PostMapping("/companies") public ResponseEntity<OfficerCompanyResponse> createCompany(@Valid @RequestBody OfficerCompanyRequest req){return ResponseEntity.status(HttpStatus.CREATED).body(service.createCompany(req));}
 @PostMapping("/recruiters") public ResponseEntity<OfficerRecruiterResponse> createRecruiter(@Valid @RequestBody OfficerRecruiterRequest req){return ResponseEntity.status(HttpStatus.CREATED).body(service.createRecruiter(req));}
 @GetMapping("/drives") public List<OfficerDriveResponse> drives(){return service.drives();}
 @PostMapping("/drives") public ResponseEntity<OfficerDriveResponse> createDrive(@Valid @RequestBody OfficerDriveRequest req){return ResponseEntity.status(HttpStatus.CREATED).body(service.createDrive(req));}
 @PatchMapping("/drives/{id}/status") public OfficerDriveResponse status(@PathVariable Long id,@Valid @RequestBody OfficerDriveStatusRequest req){return service.updateDriveStatus(id,req);}
}
