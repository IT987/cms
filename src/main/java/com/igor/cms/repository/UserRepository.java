package com.igor.cms.repository;

import com.igor.cms.model.User;
import com.igor.cms.model.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRolesContaining(Role role);
    
    boolean existsByEmail(String email);
}