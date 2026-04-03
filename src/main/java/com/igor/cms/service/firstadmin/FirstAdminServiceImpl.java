package com.igor.cms.service.firstadmin;

import com.igor.cms.exception.*;
import com.igor.cms.model.*;
import com.igor.cms.repository.*;
import com.igor.cms.service.password.PasswordService;
import com.igor.cms.service.validation.PasswordPolicyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class FirstAdminServiceImpl implements FirstAdminService {

    private final AdminSetupTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final PasswordPolicyService passwordPolicyService;

    public FirstAdminServiceImpl(AdminSetupTokenRepository tokenRepository,
                                 UserRepository userRepository,
                                 PasswordService passwordService,
                                 PasswordPolicyService passwordPolicyService) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.passwordPolicyService = passwordPolicyService;
    }

    @Transactional
    @Override
    public void completeSetup(String tokenValue, String password) {

        AdminSetupToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new TokenInvalidException("Invalid token"));

        if (token.isUsed()) {
            throw new TokenInvalidException("Token already used");
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidException("Token expired");
        }

        User user = userRepository.findByEmail(token.getEmail())
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        passwordPolicyService.validate(
                password,
                user.getFirstName(),
                user.getLastName()
        );

        user.setPassword(passwordService.encode(password));
        user.setEnabled(true);

        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);
    }
}