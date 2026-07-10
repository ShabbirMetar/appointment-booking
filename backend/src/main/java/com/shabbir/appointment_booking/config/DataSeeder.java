package com.shabbir.appointment_booking.config;

import com.shabbir.appointment_booking.entity.User;
import com.shabbir.appointment_booking.enums.Role;
import com.shabbir.appointment_booking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${ADMIN_EMAIL}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        try {
            if (userRepository.findByEmail(adminEmail).isEmpty()) {

                User admin = User.builder()
                        .name("Department Admin")
                        .email(adminEmail)
                        .password(passwordEncoder.encode(adminPassword))
                        .role(Role.ADMIN)
                        .isVerified(true)
                        .failedLoginAttempts(0)
                        .build();

                userRepository.save(admin);
                System.out.println("Admin account created: " + adminEmail);
            } else {
                System.out.println("Admin account already exists");
            }
        } catch (Exception e) {
            System.out.println("Admin seeding skipped: " + e.getMessage());
        }
    }
}