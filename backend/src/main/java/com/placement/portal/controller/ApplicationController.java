package com.placement.portal.controller;

import com.placement.portal.dto.*;
import com.placement.portal.service.ApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
public class ApplicationController {
    private final ApplicationService service;
    public ApplicationController(ApplicationService service) { this.service=service; }

    @GetMapping("/api/students/me/eligibility/{jobId}")
    public EligibilityResponse eligibility(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId) {
        return service.eligibility(Long.parseLong(jwt.getSubject()),jobId);
    }
    @PostMapping("/api/students/me/applications")
    public ResponseEntity<ApplicationResponse> apply(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody ApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.apply(Long.parseLong(jwt.getSubject()),request.jobId()));
    }
    @GetMapping("/api/students/me/applications")
    public List<ApplicationResponse> myApplications(@AuthenticationPrincipal Jwt jwt) {
        return service.myApplications(Long.parseLong(jwt.getSubject()));
    }
    @GetMapping("/api/recruiter/jobs/{jobId}/applications")
    public List<ApplicationResponse> jobApplications(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId) {
        return service.jobApplications(Long.parseLong(jwt.getSubject()),jobId);
    }
    @PatchMapping("/api/recruiter/jobs/{jobId}/applications/{applicationId}")
    public ApplicationResponse status(@AuthenticationPrincipal Jwt jwt,@PathVariable Long jobId,
        @PathVariable Long applicationId,@Valid @RequestBody ApplicationStatusRequest request) {
        return service.updateStatus(Long.parseLong(jwt.getSubject()),jobId,applicationId,request.status());
    }
}
