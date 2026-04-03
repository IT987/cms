package com.igor.cms.service.auth;

import com.igor.cms.exception.UserNotFoundException;
import com.igor.cms.model.User;
import com.igor.cms.repository.UserRepository;
import com.igor.cms.security.CustomUserDetails;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));

        return new CustomUserDetails(user);
    }
}