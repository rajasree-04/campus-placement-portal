package com.placement.portal.integration;

import com.placement.portal.entity.Company;
import com.placement.portal.entity.Job;
import com.placement.portal.repository.CompanyRepository;
import com.placement.portal.repository.JobRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

/** Tests REAL Flyway SQL migrations V1 and V2 in a fresh disposable MySQL 8.4. */
@Testcontainers
@SpringBootTest(properties = {
    "spring.flyway.enabled=true",
    "spring.flyway.baseline-on-migrate=false",
    "spring.jpa.hibernate.ddl-auto=validate",
    "spring.jpa.show-sql=false",
    "app.bootstrap.recruiter-email=",
    "app.bootstrap.officer-email="
})
@Transactional
class FlywayMigrationIntegrationTest {
    @Container
    static final MySQLContainer<?> mysql =
        new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("placement_migrations_test")
            .withUsername("testuser")
            .withPassword("testpassword");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired JdbcTemplate jdbc;
    @Autowired CompanyRepository companies;
    @Autowired JobRepository jobs;

    @Test
    void freshDatabaseGetsBothVersionedMigrations() {
        Integer applied = jdbc.queryForObject(
            "SELECT COUNT(*) FROM flyway_schema_history WHERE success=1 AND version IN ('1','2')",
            Integer.class);
        assertEquals(2, applied);
        Integer tables = jdbc.queryForObject(
            "SELECT COUNT(*) FROM information_schema.tables " +
            "WHERE table_schema=DATABASE() AND table_name IN " +
            "('users','students','companies','jobs','applications','recruiter_profiles','placement_drives','interview_schedules')",
            Integer.class);
        assertEquals(8, tables);
    }

    @Test
    void v2IndexExists() {
        Integer indexes = jdbc.queryForObject(
            "SELECT COUNT(*) FROM information_schema.statistics " +
            "WHERE table_schema=DATABASE() AND table_name='jobs' " +
            "AND index_name='idx_jobs_status_deadline'",
            Integer.class);
        assertEquals(2, indexes); // two indexed columns
    }

    @Test
    void flywaySchemaWorksWithActualJpaMappings() {
        Company company = companies.saveAndFlush(new Company(
            "Migration Test Co", "Software", null, null));
        Job saved = jobs.saveAndFlush(new Job(company, "Junior Developer", "Java",
            new BigDecimal("7.50"), new BigDecimal("8.00"),
            LocalDate.of(2099,12,31), Job.Status.OPEN));
        Job fetched = jobs.findById(saved.getJobId()).orElseThrow();
        assertEquals("Junior Developer", fetched.getJobTitle());
    }
}
