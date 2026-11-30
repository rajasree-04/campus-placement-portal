package com.placement.portal.setup;

import com.placement.portal.entity.*;
import com.placement.portal.repository.*;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RecruiterBootstrap implements ApplicationRunner {
    private final UserRepository users;
    private final CompanyRepository companies;
    private final RecruiterProfileRepository recruiters;
    private final PasswordEncoder encoder;

    @Value("${app.bootstrap.recruiter-email:}") private String email;
    @Value("${app.bootstrap.recruiter-password:}") private String password;
    @Value("${app.bootstrap.recruiter-company-id:0}") private long companyId;
    @Value("${app.bootstrap.recruiter-name:Demo Recruiter}") private String name;

    public RecruiterBootstrap(UserRepository users, CompanyRepository companies,
            RecruiterProfileRepository recruiters, PasswordEncoder encoder) {
        this.users = users;
        this.companies = companies;
        this.recruiters = recruiters;
        this.encoder = encoder;
    }

    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank() && companyId == 0) return;
        if (email.isBlank() || (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) || companyId <= 0) {
            throw new IllegalStateException("Bootstrap needs email, 12+ character password and company ID");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(normalized)) {
            throw new IllegalStateException("Recruiter bootstrap email already exists; unset bootstrap variables and restart");
        }
        Company company = companies.findById(companyId).orElseThrow(() ->
            new IllegalStateException("Bootstrap company ID does not exist"));
        User user = users.saveAndFlush(new User(name.trim(), normalized,
            encoder.encode(password), User.Role.RECRUITER));
        recruiters.saveAndFlush(new RecruiterProfile(user, company));
        // Do not print the password or the resulting hash.
        System.out.println("Local recruiter account provisioned. Remove BOOTSTRAP_RECRUITER_* variables before next startup.");
    }
}
