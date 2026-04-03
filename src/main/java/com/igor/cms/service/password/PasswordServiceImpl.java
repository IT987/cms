package com.igor.cms.service.password;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.igor.cms.exception.*;
import com.igor.cms.model.*;
import com.igor.cms.repository.*;
import com.igor.cms.service.email.EmailService;
import com.igor.cms.service.validation.PasswordPolicyService;

@Service
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyService passwordValidator;
    private final EmailService emailService;

    public PasswordServiceImpl(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordPolicyService passwordValidator,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordValidator = passwordValidator;
        this.emailService = emailService;
    }

    // ✅ central encoding method
    @Override
    public String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public void updatePassword(Long userId, String newPassword) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        passwordValidator.validate(newPassword, user.getFirstName(), user.getLastName());

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void createResetToken(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        tokenRepository.deleteByUserId(user.getId());

        String tokenValue = UUID.randomUUID().toString();

        PasswordResetToken token = new PasswordResetToken();
        token.setToken(tokenValue);
        token.setExpiration(LocalDateTime.now().plusMinutes(30));
        token.setUser(user);

        tokenRepository.save(token);

        String resetLink = "http://localhost:8086/reset-password?token=" + tokenValue;

        emailService.sendPasswordResetEmail(user.getEmail(), resetLink);
    }

    @Transactional
    @Override
    public void resetPassword(String token, String password, String confirmPassword) {

        if (!password.equals(confirmPassword)) {
            throw new PasswordValidationException("Passwords do not match");
        }

        PasswordResetToken prt = tokenRepository.findByToken(token)
                .orElseThrow(() -> new TokenInvalidException("Invalid token"));

        if (prt.getExpiration().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidException("Token expired");
        }

        User user = prt.getUser();

        passwordValidator.validate(password, user.getFirstName(), user.getLastName());

        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);

        tokenRepository.delete(prt);
    }

    @Override
    public void setupAdminPassword(String email, String password, String confirmPassword) {

        if (!password.equals(confirmPassword)) {
            throw new PasswordValidationException("Passwords do not match");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        passwordValidator.validate(password, user.getFirstName(), user.getLastName());

        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);

        userRepository.save(user);
    }
}