package com.placement.portal.integration;

import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.math.BigDecimal;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Real MySQL integration tests. This is an isolated, disposable database.
 * Test-only ddl-auto=create-drop verifies the JPA-generated schema but does
 * NOT validate the historical manual production SQL migrations.
 */
@Testcontainers
@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false",
    "spring.jpa.show-sql=false",
    "app.bootstrap.recruiter-email=",
    "app.bootstrap.officer-email="
})
@Transactional
class MySqlRepositoryIntegrationTest {

    @Container
    static final MySQLContainer<?> mysql =
        new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("placement_integration_test")
            .withUsername("testuser")
            .withPassword("testpassword");

    @DynamicPropertySource
    static void dataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired UserRepository users;
    @Autowired StudentRepository students;
    @Autowired CompanyRepository companies;
    @Autowired JobRepository jobs;
    @Autowired ApplicationRepository applications;
    @Autowired InterviewScheduleRepository interviews;
    @Autowired EntityManager entityManager;

    private Student student(String email, String roll, String cgpa) {
        User user = users.saveAndFlush(new User(
            "Test Student", email, "test-hash-not-a-real-password", User.Role.STUDENT));
        return students.saveAndFlush(new Student(
            user, roll, "CSE", new BigDecimal(cgpa), 2027));
    }

    private Job job(String title, BigDecimal requiredCgpa) {
        Company company = companies.saveAndFlush(
            new Company("Integration Test Co", "Software", null, null));
        return jobs.saveAndFlush(new Job(company, title, "Testing", requiredCgpa,
            new BigDecimal("8.00"), LocalDate.of(2099, 12, 31), Job.Status.OPEN));
    }

    @Test
    void publicJobListingLoadsCompanyWithoutLazyFollowUpQueries() {
        Company company = companies.saveAndFlush(
            new Company("Fetch Plan Test Co", "Software", null, null));
        jobs.saveAndFlush(new Job(company, "Performance Test Job", "Test",
            new BigDecimal("7.00"), new BigDecimal("8.00"),
            LocalDate.of(2099, 12, 31), Job.Status.OPEN));

        entityManager.clear(); // Ensure results are not already loaded in first-level cache.
        List<Job> listing = jobs.findAllByOrderByJobIdAsc();
        assertFalse(listing.isEmpty());
        for (Job opportunity : listing) {
            assertTrue(entityManager.getEntityManagerFactory()
                .getPersistenceUnitUtil().isLoaded(opportunity, "company"),
                "Company must already be fetched in the public jobs listing");
            assertNotNull(opportunity.getCompany().getCompanyName());
        }
    }

    @Test
    void persistedStudentCanBeRetrievedThroughUserRelationship() {
        Student saved = student("student-relation@example.test", "IT-R001", "8.75");
        Student found = students.findByUser_UserId(saved.getUser().getUserId()).orElseThrow();
        assertEquals(saved.getStudentId(), found.getStudentId());
        assertEquals("IT-R001", found.getRollNumber());
        assertEquals(0, found.getCgpa().compareTo(new BigDecimal("8.75")));
    }

    @Test
    void duplicateUserEmailIsRejectedByMySqlUniqueConstraint() {
        users.saveAndFlush(new User("First", "duplicate@example.test", "hash1", User.Role.STUDENT));
        assertThrows(DataIntegrityViolationException.class, () ->
            users.saveAndFlush(new User("Second", "duplicate@example.test", "hash2", User.Role.STUDENT)));
    }

    @Test
    void sameStudentCannotApplyTwiceForTheSameJob() {
        Student applicant = student("unique-application@example.test", "IT-R002", "9.00");
        Job opportunity = job("Backend Engineer", new BigDecimal("7.50"));
        applications.saveAndFlush(new Application(applicant, opportunity));
        assertThrows(DataIntegrityViolationException.class, () ->
            applications.saveAndFlush(new Application(applicant, opportunity)));
    }

    @Test
    void applicationQueriesReturnOnlyTheRequestedStudentsRows() {
        Student one = student("one@example.test", "IT-R003", "8.40");
        Student two = student("two@example.test", "IT-R004", "8.10");
        Job opportunity = job("Data Engineer", new BigDecimal("7.50"));
        applications.saveAndFlush(new Application(one, opportunity));
        applications.saveAndFlush(new Application(two, opportunity));
        assertEquals(1, applications.findByStudent_StudentIdOrderByApplicationIdDesc(one.getStudentId()).size());
        assertEquals(2, applications.findByJob_JobIdOrderByApplicationIdAsc(opportunity.getJobId()).size());
        assertEquals(2L, applications.countDistinctApplicants());
    }

    @Test
    void sameApplicationCannotHaveTwoInterviewRowsForOneRound() {
        Student applicant = student("interview@example.test", "IT-R005", "9.20");
        Job opportunity = job("Platform Engineer", new BigDecimal("7.50"));
        Application application = applications.saveAndFlush(new Application(applicant, opportunity));
        LocalDateTime time = LocalDateTime.of(2099, 8, 10, 9, 30);
        interviews.saveAndFlush(new InterviewSchedule(application, 1, "Technical", time,
            InterviewSchedule.Mode.ONLINE, "Private meeting details"));
        // Different round numbers are allowed, but a duplicated round must fail.
        interviews.saveAndFlush(new InterviewSchedule(application, 2, "HR", time.plusDays(1),
            InterviewSchedule.Mode.ONLINE, "Private meeting details"));
        assertEquals(2, interviews.findByApplication_ApplicationIdOrderByRoundNumberAsc(
            application.getApplicationId()).size());
        assertThrows(DataIntegrityViolationException.class, () ->
            interviews.saveAndFlush(new InterviewSchedule(application, 1, "Duplicate", time.plusDays(2),
                InterviewSchedule.Mode.ONLINE, "Private meeting details")));
    }
}
