package com.nubt.resumeanalyzer.config;

import com.nubt.resumeanalyzer.entity.Role;
import com.nubt.resumeanalyzer.entity.User;
import com.nubt.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates a default admin account on first start so admin APIs can be tested. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String email = "admin@resumeai.com";
        if (!userRepository.existsByEmail(email)) {
            User admin = new User();
            admin.setFullName("System Admin");
            admin.setEmail(email);
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
