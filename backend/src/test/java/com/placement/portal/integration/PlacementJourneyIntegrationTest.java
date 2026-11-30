package com.placement.portal.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.portal.entity.User;
import com.placement.portal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs a REAL HTTP-controller + security + JPA + Flyway journey with disposable MySQL.
 * The only fake component is MockMvc's servlet transport: business and persistence are real.
 * Does not modify the user's local MySQL or require previously created demo accounts.
 */
@Testcontainers
@SpringBootTest(properties = {
    "spring.flyway.enabled=true",
    "spring.flyway.baseline-on-migrate=false",
    "spring.jpa.hibernate.ddl-auto=validate",
    "spring.jpa.show-sql=false",
    "app.bootstrap.recruiter-email=",
    "app.bootstrap.officer-email="
})
@AutoConfigureMockMvc
class PlacementJourneyIntegrationTest {
    @Container
    static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4")
        .withDatabaseName("placement_journey_test")
        .withUsername("journey_user")
        .withPassword("journey_password");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    
private String post(String url, String token, Object body, int expected) throws Exception {

    var request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders
            .post(url)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsBytes(body));

    if (token != null) {
        request.header("Authorization", "Bearer " + token);
    }

    return mvc.perform(request)
            .andExpect(status().is(expected))
            .andReturn()
            .getResponse()
            .getContentAsString();
}


    private String getJson(String url, String token, int expected) throws Exception {
        var request = get(url);
        if (token != null) request.header("Authorization", "Bearer " + token);
        return mvc.perform(request).andExpect(status().is(expected))
            .andReturn().getResponse().getContentAsString();
    }

    private String patchJson(String url, String token, Object body, int expected) throws Exception {
        var request = patch(url).contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsBytes(body));
        if (token != null) request.header("Authorization", "Bearer " + token);
        return mvc.perform(request).andExpect(status().is(expected))
            .andReturn().getResponse().getContentAsString();
    }

    private JsonNode parse(String value) throws Exception { return json.readTree(value); }
    private String login(String email, String password) throws Exception {
        var result = parse(post("/api/auth/login", null,
            new Credentials(email, password), 200));
        assertEquals("Bearer", result.path("tokenType").asText());
        String token = result.path("accessToken").asText();
        assertTrue(token.split("\\.").length == 3, "Expected signed JWT");
        return token;
    }

    private record Credentials(String email, String password) {}

    @Test
    void officerToRecruiterToStudentToInterviewCompleteJourney() throws Exception {
        // Unique fixture names protect this test from unrelated data within its disposable DB.
        String unique = UUID.randomUUID().toString().substring(0, 8);
        String officerEmail = "officer-" + unique + "@example.test";
        String recruiterEmail = "recruiter-" + unique + "@example.test";
        String studentEmail = "student-" + unique + "@example.test";
        String strongPassword = "ExamplePass1234!";
        users.saveAndFlush(new User("Demo Placement Officer", officerEmail,
            encoder.encode(strongPassword), User.Role.OFFICER));
        String officer = login(officerEmail, strongPassword);

        // Role boundaries: a student-only endpoint must not be available to the officer.
        getJson("/api/students/me", officer, 403);

        var company = parse(post("/api/officer/companies", officer,
            java.util.Map.of("companyName", "Journey Tech " + unique,
                "industry", "Software"), 201));
        long companyId = company.path("companyId").asLong();
        assertTrue(companyId > 0);

        var recruiter = parse(post("/api/officer/recruiters", officer,
            java.util.Map.of("companyId", companyId, "fullName", "Demo Recruiter",
                "email", recruiterEmail, "temporaryPassword", strongPassword), 201));
        assertEquals("RECRUITER", recruiter.path("role").asText());
        String recruiterToken = login(recruiterEmail, strongPassword);
        post("/api/officer/companies", recruiterToken,
            java.util.Map.of("companyName", "Unauthorized"), 403);

        LocalDate futureDay = LocalDate.now(ZoneOffset.UTC).plusDays(20);
        var drive = parse(post("/api/officer/drives", officer,
            java.util.Map.of("companyId", companyId, "driveTitle", "Placement Drive " + unique,
                "driveDate", futureDay.toString()), 201));
        long driveId = drive.path("driveId").asLong();

        var job = parse(post("/api/recruiter/jobs", recruiterToken,
            java.util.Map.of("jobTitle", "Junior Java Developer", "jobDescription", "Campus recruitment",
                "minimumCgpa", 7.0, "salaryLpa", 8.5,
                "applicationDeadline", futureDay.toString(), "status", "OPEN"), 201));
        long jobId = job.path("jobId").asLong();
        assertTrue(jobId > 0);
        var link = parse(post("/api/officer/drives/" + driveId + "/jobs", officer,
            java.util.Map.of("jobId", jobId), 201));
        assertEquals(jobId, link.path("jobId").asLong());

        var student = parse(post("/api/auth/register", null,
            java.util.Map.of("fullName", "Demo Student", "email", studentEmail,
                "password", strongPassword), 201));
        assertEquals("STUDENT", student.path("role").asText());
        String studentToken = login(studentEmail, strongPassword);
        getJson("/api/officer/dashboard", studentToken, 403);
        post("/api/recruiter/jobs", studentToken, java.util.Map.of(), 403);

        var profile = parse(post("/api/students/me", studentToken,
            java.util.Map.of("rollNumber", "TEST" + unique, "branch", "CSE",
                "cgpa", 8.4, "graduationYear", 2027), 201));
        assertEquals("CSE", profile.path("branch").asText());
        var eligibility = parse(getJson("/api/students/me/eligibility/" + jobId,
            studentToken, 200));
        assertTrue(eligibility.path("eligible").asBoolean(),
            "Student with 8.4 CGPA should qualify for 7.0 minimum");

        var app = parse(post("/api/students/me/applications", studentToken,
            java.util.Map.of("jobId", jobId), 201));
        long applicationId = app.path("applicationId").asLong();
        assertEquals("APPLIED", app.path("status").asText());
        post("/api/students/me/applications", studentToken,
            java.util.Map.of("jobId", jobId), 409); // duplicate rejected
        assertFalse(parse(getJson("/api/students/me/eligibility/" + jobId,
            studentToken, 200)).path("eligible").asBoolean());
        assertEquals(1, parse(getJson("/api/students/me/applications", studentToken, 200)).size());

        String applicationsPath = "/api/recruiter/jobs/" + jobId + "/applications";
        assertEquals(1, parse(getJson(applicationsPath, recruiterToken, 200)).size());
        var shortlisted = parse(patchJson(applicationsPath + "/" + applicationId,
            recruiterToken, java.util.Map.of("status", "SHORTLISTED"), 200));
        assertEquals("SHORTLISTED", shortlisted.path("status").asText());

        String interviewsPath = applicationsPath + "/" + applicationId + "/interviews";
        String appointment = LocalDateTime.now(ZoneOffset.UTC).plusDays(3).withNano(0).toString();
        var interview = parse(post(interviewsPath, recruiterToken,
            java.util.Map.of("roundName", "Technical Round 1", "scheduledAt", appointment,
                "mode", "ONLINE", "meetingDetails", "Internal demo meeting"), 201));
        long interviewId = interview.path("interviewId").asLong();
        assertEquals(1, interview.path("roundNumber").asInt());
        assertEquals("SCHEDULED", interview.path("status").asText());
        assertEquals(1, parse(getJson("/api/students/me/interviews", studentToken, 200)).size());

        // IMPORTANT: an outcome cannot be entered BEFORE a future scheduled interview.
        patchJson(interviewsPath + "/" + interviewId + "/outcome", recruiterToken,
            java.util.Map.of("outcome", "PASSED"), 409);
        // Consequently, a recruiter cannot skip straight to SELECTED.
        patchJson(applicationsPath + "/" + applicationId, recruiterToken,
            java.util.Map.of("status", "SELECTED"), 409);

        var dashboard = parse(getJson("/api/officer/dashboard", officer, 200));
        assertTrue(dashboard.path("totalApplications").asLong() >= 1,
            "Officer must see the created application");
    }
}
