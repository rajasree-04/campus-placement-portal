package com.placement.portal.setup;

import com.placement.portal.entity.User;
import com.placement.portal.repository.UserRepository;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Local-development only. Remove its environment variables after provisioning. */
@Component
public class OfficerBootstrap implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.bootstrap.officer-email:}") private String email;
    @Value("${app.bootstrap.officer-password:}") private String password;
    @Value("${app.bootstrap.officer-name:Demo Placement Officer}") private String name;

    public OfficerBootstrap(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) return;
        if (email.isBlank() || (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) || name.isBlank()) {
            throw new IllegalStateException("Officer bootstrap requires email, name, and a 12+ character password");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(normalized)) {
            throw new IllegalStateException("Officer email already exists; clear bootstrap variables and restart");
        }
        users.saveAndFlush(new User(name.trim(), normalized,
            encoder.encode(password), User.Role.OFFICER));
        System.out.println("Local officer created. Unset BOOTSTRAP_OFFICER_* variables and restart.");
    }
}
