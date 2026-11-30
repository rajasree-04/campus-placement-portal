package com.placement.portal.controller;

import com.placement.portal.dto.JobResponse;
import com.placement.portal.dto.RecruiterJobRequest;
import com.placement.portal.service.RecruiterJobService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiter/jobs")
public class RecruiterJobController {
    private final RecruiterJobService service;

    public RecruiterJobController(RecruiterJobService service) { this.service = service; }

    @GetMapping
    public List<JobResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.myJobs(Long.parseLong(jwt.getSubject()));
    }

    @PostMapping
    public ResponseEntity<JobResponse> create(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody RecruiterJobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
            service.create(Long.parseLong(jwt.getSubject()), request));
    }

    @PutMapping("/{jobId}")
    public JobResponse update(@AuthenticationPrincipal Jwt jwt,
            @PathVariable Long jobId, @Valid @RequestBody RecruiterJobRequest request) {
        return service.update(Long.parseLong(jwt.getSubject()), jobId, request);
    }
}
