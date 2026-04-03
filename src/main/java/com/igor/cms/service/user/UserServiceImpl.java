package com.igor.cms.service.user;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.igor.cms.dto.UserCreateDTO;
import com.igor.cms.dto.UserResponseDTO;
import com.igor.cms.dto.UserUpdateDTO;
import com.igor.cms.exception.EmailAlreadyExistsException;
import com.igor.cms.exception.UserNotFoundException;
import com.igor.cms.mapper.UserMapper;
import com.igor.cms.model.User;
import com.igor.cms.model.enums.Role;
import com.igor.cms.repository.UserRepository;
import com.igor.cms.service.password.PasswordService;
import com.igor.cms.service.validation.PasswordPolicyService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final PasswordPolicyService passwordPolicyService;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordService passwordService,
                           PasswordPolicyService passwordPolicyService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.passwordPolicyService = passwordPolicyService;
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
    }

    // =========================
    // NORMAL CREATE USER (MAIN FLOW)
    // =========================
    @Override
    public UserResponseDTO createUser(UserCreateDTO dto) {

        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("User already exists");
        }

        // validate password ALWAYS
        passwordPolicyService.validate(
                dto.getPassword(),
                dto.getFirstName(),
                dto.getLastName()
        );

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());

        user.setRoles(
                dto.getRoles() == null || dto.getRoles().isEmpty()
                        ? Set.of(Role.USER)
                        : dto.getRoles()
        );

        // ACTIVE USER ALWAYS
        user.setPassword(passwordService.encode(dto.getPassword()));
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        return UserMapper.toDTO(savedUser);
    }

    // =========================
    // BOOTSTRAP ADMIN ACTIVATION ONLY
    // =========================
    @Override
    public void activateUser(String email, String rawPassword) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + email));

        // safety: only for bootstrap admin (optional check)
        if (user.isEnabled()) {
            throw new IllegalStateException("User already active");
        }

        passwordPolicyService.validate(
                rawPassword,
                user.getFirstName(),
                user.getLastName()
        );

        user.setPassword(passwordService.encode(rawPassword));
        user.setEnabled(true);

        userRepository.save(user);
    }

    // =========================
    // READ OPERATIONS
    // =========================
    @Override
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserMapper::toDTO)
                .toList();
    }

    @Override
    public UserResponseDTO getUserById(Long id) {
        return UserMapper.toDTO(getUserOrThrow(id));
    }

    @Override
    public UserResponseDTO getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserMapper::toDTO)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + email));
    }

    @Override
    public List<UserResponseDTO> getUsersByRole(Role role) {
        return userRepository.findByRolesContaining(role)
                .stream()
                .map(UserMapper::toDTO)
                .toList();
    }

    // =========================
    // UPDATE USER
    // =========================
    @Override
    public UserResponseDTO updateUser(Long id, UserUpdateDTO dto) {

        User user = getUserOrThrow(id);

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());

        if (dto.getRoles() != null && !dto.getRoles().isEmpty()) {
            user.setRoles(dto.getRoles());
        }

        user.setEnabled(dto.isEnabled());

        return UserMapper.toDTO(userRepository.save(user));
    }

    // =========================
    // TOGGLE ENABLED
    // =========================
    @Override
    public void toggleUserEnabled(Long id) {

        User user = getUserOrThrow(id);

        user.setEnabled(!user.isEnabled());

        userRepository.save(user);
    }

    // =========================
    // DELETE USER
    // =========================
    @Transactional
    @Override
    public void deleteUser(Long id) {

        User user = getUserOrThrow(id);

        userRepository.delete(user);
    }

    // =========================
    // EXISTS BY EMAIL
    // =========================
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}