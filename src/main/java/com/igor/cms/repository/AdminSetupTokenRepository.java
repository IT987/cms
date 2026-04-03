package com.igor.cms.repository;

import com.igor.cms.model.AdminSetupToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminSetupTokenRepository extends JpaRepository<AdminSetupToken, Long> {

    Optional<AdminSetupToken> findByToken(String token);

    Optional<AdminSetupToken> findFirstByEmailAndUsedFalse(String email);
}