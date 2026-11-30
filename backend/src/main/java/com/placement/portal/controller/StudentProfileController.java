package com.placement.portal.controller;

import com.placement.portal.dto.StudentProfileRequest;
import com.placement.portal.dto.StudentProfileResponse;
import com.placement.portal.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students/me")
public class StudentProfileController {
    private final StudentProfileService profiles;

    public StudentProfileController(StudentProfileService profiles) {
        this.profiles = profiles;
    }

    private Long currentUserId(Jwt jwt) {
        try { return Long.valueOf(jwt.getSubject()); }
        catch (NumberFormatException ex) {
            throw new org.springframework.web.server.ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid token subject");
        }
    }

    @GetMapping
    public StudentProfileResponse getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        return profiles.getMine(currentUserId(jwt));
    }

    @PostMapping
    public ResponseEntity<StudentProfileResponse> createMyProfile(
        @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody StudentProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(profiles.createMine(currentUserId(jwt), request));
    }

    @PutMapping
    public StudentProfileResponse updateMyProfile(
        @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody StudentProfileRequest request) {
        return profiles.updateMine(currentUserId(jwt), request);
    }
}
