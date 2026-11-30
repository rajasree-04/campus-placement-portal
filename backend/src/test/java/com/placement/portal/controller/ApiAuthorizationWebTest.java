package com.placement.portal.controller;

import com.placement.portal.dto.OfficerDashboardResponse;
import com.placement.portal.dto.AuthResponse;
import com.placement.portal.service.AuthService;
import com.placement.portal.repository.UserRepository;
import com.placement.portal.security.SecurityConfig;
import com.placement.portal.service.JobService;
import com.placement.portal.service.OfficerDashboardService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** HTTP slice test: runs the real SecurityFilterChain without connecting to MySQL. */
@WebMvcTest(controllers = {JobController.class, OfficerDashboardController.class, AuthController.class})
@Import(SecurityConfig.class)
class ApiAuthorizationWebTest {
    @Autowired MockMvc mvc;
    @Autowired JwtEncoder encoder;
    @MockitoBean JobService jobs;
    @MockitoBean OfficerDashboardService dashboard;
    @MockitoBean UserRepository users;
    @MockitoBean AuthService auth;

    private String token(String role) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("campus-placement-portal")
            .subject("41")
            .issuedAt(now)
            .expiresAt(now.plusSeconds(600))
            .claim("role", role)
            .build();
        return encoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(), claims
        )).getTokenValue();
    }

    @Test void publicJobsCanBeReadWithoutLogin() throws Exception {
        when(jobs.getAllJobs()).thenReturn(List.of());
        mvc.perform(get("/api/jobs"))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(content().json("[]"));
    }

    @Test void dashboardRejectsAnonymousRequests() throws Exception {
        mvc.perform(get("/api/officer/dashboard"))
            .andExpect(status().isUnauthorized());
        verifyNoInteractions(dashboard);
    }

    @Test void dashboardRejectsStudentToken() throws Exception {
        mvc.perform(get("/api/officer/dashboard")
            .header("Authorization", "Bearer " + token("STUDENT")))
            .andExpect(status().isForbidden());
        verifyNoInteractions(dashboard);
    }

    @Test void dashboardRejectsInvalidToken() throws Exception {
        mvc.perform(get("/api/officer/dashboard")
            .header("Authorization", "Bearer malformed.jwt.value"))
            .andExpect(status().isUnauthorized());
        verifyNoInteractions(dashboard);
    }

    @Test void dashboardAllowsOfficerToken() throws Exception {
        when(dashboard.summary()).thenReturn(new OfficerDashboardResponse(
            3, 2, 1, 2, 1, 4, 2,
            Map.of("APPLIED", 2L, "SHORTLISTED", 1L, "SELECTED", 1L, "REJECTED", 0L)));
        mvc.perform(get("/api/officer/dashboard")
            .header("Authorization", "Bearer " + token("OFFICER")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.registeredStudents").value(3))
            .andExpect(jsonPath("$.applicationStatuses.SELECTED").value(1));
        verify(dashboard).summary();
    }
    @Test void publicApiHasDefensiveSecurityHeaders() throws Exception {
        when(jobs.getAllJobs()).thenReturn(List.of());
        mvc.perform(get("/api/jobs"))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("Referrer-Policy", "no-referrer"))
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")));
    }

    @Test void tokenResponseIsNotCacheable() throws Exception {
        when(auth.login(any())).thenReturn(new AuthResponse("fake-token", "Bearer", 1800));
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"asha@example.test\",\"password\":\"ExamplePass1234!\"}"))
            .andExpect(status().isOk())
            .andExpect(header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
            .andExpect(jsonPath("$.accessToken").value("fake-token"));
    }
}

