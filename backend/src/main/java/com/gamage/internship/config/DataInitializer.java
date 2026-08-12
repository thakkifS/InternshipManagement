package com.gamage.internship.config;

import com.gamage.internship.document.User;
import com.gamage.internship.model.Role;
import com.gamage.internship.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import java.time.LocalDateTime;

@Component
@Order(2)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createIfMissing(
                "admin@gamage.com",
                "admin123",
                "Admin User",
                Role.ADMIN,
                null,
                "Gamage Recruiters"
        );
        createIfMissing(
                "intern@gamage.com",
                "intern123",
                "Intern User",
                Role.INTERN,
                "INT001",
                "SLIIT"
        );
    }

    private void createIfMissing(String email, String password, String fullName,
                                 Role role, String internId, String university) {
        if (userRepository.existsByEmail(email)) return;

        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .fullName(fullName)
                .role(role)
                .internId(internId)
                .university(university)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
        userRepository.save(user);
    }
}
