package com.igor.cms.config;

import com.igor.cms.model.User;
import com.igor.cms.model.AdminSetupToken;
import com.igor.cms.model.enums.Role;
import com.igor.cms.repository.UserRepository;
import com.igor.cms.repository.AdminSetupTokenRepository;
import com.igor.cms.service.email.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Component
@Order(1)
public class DataInitializer implements CommandLineRunner {

    @Value("${app.admin.first-name}")
    private String adminFirstName;

    @Value("${app.admin.last-name}")
    private String adminLastName;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    private final UserRepository userRepository;
    private final AdminSetupTokenRepository tokenRepository;
    private final EmailService emailService;

    public DataInitializer(UserRepository userRepository,
                           AdminSetupTokenRepository tokenRepository,
                           EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public void run(String... args) {

        System.out.println("🚀 Initializing admin bootstrap...");

        User existingAdmin = userRepository.findByEmail(adminEmail).orElse(null);

        if (existingAdmin == null) {

            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setFirstName(adminFirstName);
            admin.setLastName(adminLastName);
            admin.setRoles(Set.of(Role.ADMIN));
            admin.setEnabled(false);

            userRepository.save(admin);

            System.out.println("✅ Admin created");
        } else {
            System.out.println("ℹ️ Admin already exists");
        }

        // ALWAYS GENERATE TOKEN (safe regeneration)
        String tokenValue = UUID.randomUUID().toString();

        AdminSetupToken token = new AdminSetupToken();
        token.setToken(tokenValue);
        token.setEmail(adminEmail);
        token.setUsed(false);
        token.setExpiresAt(LocalDateTime.now().plusHours(24));

        tokenRepository.save(token);

        String link = baseUrl.endsWith("/")
                ? baseUrl + "setup-admin?token=" + tokenValue
                : baseUrl + "/setup-admin?token=" + tokenValue;

        emailService.sendSimpleEmail(
                adminEmail,
                "First Admin Setup",
                "Click to activate admin:\n\n" + link
        );

        System.out.println("📧 Setup email sent");
    }
}