package com.igor.cms.service.token;

import com.igor.cms.exception.TokenInvalidException;
import com.igor.cms.model.AdminSetupToken;
import com.igor.cms.repository.AdminSetupTokenRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminSetupTokenService {

    private final AdminSetupTokenRepository tokenRepository;

    public AdminSetupTokenService(AdminSetupTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    // =========================
    // ONLY VALIDATE (NO CONSUME)
    // =========================
    public AdminSetupToken validateToken(String tokenValue) {

        AdminSetupToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new TokenInvalidException("Invalid token"));

        if (token.isUsed()) {
            throw new TokenInvalidException("Token already used");
        }

        if (token.getExpiresAt() == null ||
            token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new TokenInvalidException("Token expired");
        }

        return token;
    }

    // =========================
    // CONSUME TOKEN (AFTER SUCCESS)
    // =========================
    public void consumeToken(String tokenValue) {

        AdminSetupToken token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new TokenInvalidException("Invalid token"));

        if (token.isUsed()) {
            throw new TokenInvalidException("Token already used");
        }

        token.setUsed(true);
        tokenRepository.save(token);
    }
}