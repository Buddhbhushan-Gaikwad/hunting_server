package com.huntingtoncare.config;

import com.huntingtoncare.user.AppRole;
import com.huntingtoncare.user.AppUser;
import com.huntingtoncare.user.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAccounts implements CommandLineRunner {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public BootstrapAccounts(AppUserRepository users, PasswordEncoder passwordEncoder, Environment environment) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        createFromEnvironment("BOOTSTRAP_ADMIN_EMAIL", "BOOTSTRAP_ADMIN_PASSWORD", "Administrator", AppRole.ADMIN);
        createFromEnvironment("BOOTSTRAP_DOCTOR_EMAIL", "BOOTSTRAP_DOCTOR_PASSWORD", "Demo Doctor", AppRole.DOCTOR);
    }

    private void createFromEnvironment(String emailKey, String passwordKey, String fullName, AppRole role) {
        String email = environment.getProperty(emailKey);
        String password = environment.getProperty(passwordKey);
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }
        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (!users.existsByEmailIgnoreCase(normalizedEmail)) {
            users.save(new AppUser(fullName, normalizedEmail, passwordEncoder.encode(password), role));
        }
    }
}