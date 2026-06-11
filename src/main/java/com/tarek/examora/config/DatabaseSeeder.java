package com.tarek.examora.config;

import com.tarek.examora.models.User;
import com.tarek.examora.models.enums.Role;
import com.tarek.examora.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Spring automatically injects your repository and BCrypt bean
    public DatabaseSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Check if ANY admin already exists in the database
        if (userRepository.findByRole(Role.ADMIN).isEmpty()) {

            System.out.println("⚠️ No Admin detected in MySQL. Seeding default Master Admin account...");

            User admin = new User();
            admin.setName("System Administrator");
            admin.setEmail("admin@examora.com");
            admin.setUsername("admin");

            // Crucial: Encode the default password using BCrypt before saving!
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);

            userRepository.save(admin);

            System.out.println("✅ Master Admin account successfully initialized!");
            System.out.println("Username: admin");
            System.out.println("Password: admin123");
        } else {
            System.out.println("🌱 Database already has an Admin profile. Skipping initialization.");
        }
    }
}