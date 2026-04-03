package com.igor.cms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Configuration class for Spring Security password encoding
@Configuration
public class PasswordConfig {

    // Define a PasswordEncoder bean to be used across the application
    // BCrypt is the recommended algorithm for hashing passwords
    @Bean
    PasswordEncoder passwordEncoder() {
        // This encoder will hash passwords when saving users
        // and check passwords during authentication
        return new BCryptPasswordEncoder();
    }
}
