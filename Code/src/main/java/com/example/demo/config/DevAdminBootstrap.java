package com.example.demo.config;

import com.example.demo.model.SiteRole;
import com.example.demo.model.ModerationAction;
import com.example.demo.repository.ModerationActionRepository;
import com.example.demo.repository.StudentRepository;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * Provides an explicitly enabled, localhost-only startup procedure for
 * promoting an existing test account to the first site administrator and
 * recording the change in the moderation audit log.
 */
@Configuration
public class DevAdminBootstrap {
    // Only for local demos: requires a previously registered account and explicit opt-in.
    // Do not enable in an externally accessible deployment; email ownership is not verified yet.
    @Bean ApplicationRunner localAdminBootstrap(StudentRepository students, ModerationActionRepository audit,
            @Value("${COUGAR_DEV_BOOTSTRAP_ENABLED:false}") boolean enabled,
            @Value("${COUGAR_DEV_BOOTSTRAP_EMAIL:}") String email,
            @Value("${server.address:}") String serverAddress) {
        return args -> {
            if (!enabled) return;
            if (!"127.0.0.1".equals(serverAddress) && !"localhost".equals(serverAddress))
                throw new IllegalStateException("Development admin bootstrap is allowed only on localhost.");
            if (students.countBySiteRole(SiteRole.SITE_ADMIN) > 0)
                throw new IllegalStateException("Admin bootstrap is disabled once a site administrator exists.");
            if (email == null || email.isBlank())
                throw new IllegalStateException("Set COUGAR_DEV_BOOTSTRAP_EMAIL to an already registered test account.");
            var student = students.findByEmailIgnoreCase(email.strip().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalStateException("Bootstrap account was not found. Register it first."));
            student.setSiteRole(SiteRole.SITE_ADMIN);
            students.saveAndFlush(student);
            audit.save(new ModerationAction(student, "DEV_ADMIN_BOOTSTRAP", student.getUserId(), null, null,
                "Local development bootstrap assigned SITE_ADMIN"));
            System.out.println("[DEV ONLY] A site administrator was assigned. Disable bootstrap variables and restart.");
        };
    }
}
