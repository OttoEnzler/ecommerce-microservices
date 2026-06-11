package com.ecommerce.user.infrastructure.config;

import com.ecommerce.user.application.port.PasswordEncoderPort;
import com.ecommerce.user.domain.model.Email;
import com.ecommerce.user.domain.model.Role;
import com.ecommerce.user.domain.model.User;
import com.ecommerce.user.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev", "seed"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(new Email("admin@ecommerce.com"))) {
            log.info("Seed data already present, skipping.");
            return;
        }

        log.info("Seeding dev data...");

        User admin = User.create(
                new Email("admin@ecommerce.com"),
                passwordEncoder.encode("Admin123!"),
                "Admin User",
                Role.ADMIN
        );
        userRepository.save(admin);

        User john = User.create(
                new Email("john@ecommerce.com"),
                passwordEncoder.encode("Customer123!"),
                "John Doe",
                Role.CUSTOMER
        );
        userRepository.save(john);

        User jane = User.create(
                new Email("jane@ecommerce.com"),
                passwordEncoder.encode("Customer123!"),
                "Jane Smith",
                Role.CUSTOMER
        );
        userRepository.save(jane);

        log.info("Seeded 3 users: admin@ecommerce.com, john@ecommerce.com, jane@ecommerce.com");
    }
}
