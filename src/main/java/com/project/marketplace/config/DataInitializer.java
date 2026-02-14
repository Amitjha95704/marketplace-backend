package com.project.marketplace.config;

import com.project.marketplace.entity.ERole;
import com.project.marketplace.entity.User;
import com.project.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Check if admin exists, if not, create one
        if (!userRepository.existsByEmail("admin@projecthub.com")) {
            User admin = new User();
            admin.setEmail("admin@projecthub.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(ERole.ROLE_ADMIN);
            userRepository.save(admin);
            System.out.println("ADMIN USER CREATED: admin@projecthub.com / admin123");
        }
    }
}