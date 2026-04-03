package com.igor.cms.service.user;

import java.util.List;

import com.igor.cms.dto.UserCreateDTO;
import com.igor.cms.dto.UserResponseDTO;
import com.igor.cms.dto.UserUpdateDTO;
import com.igor.cms.model.enums.Role;

public interface UserService {

    UserResponseDTO createUser(UserCreateDTO dto);

    void activateUser(String email, String rawPassword);

    boolean existsByEmail(String email);

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(Long id);

    UserResponseDTO getUserByEmail(String email);

    List<UserResponseDTO> getUsersByRole(Role role);

    UserResponseDTO updateUser(Long id, UserUpdateDTO dto);

    void toggleUserEnabled(Long id);

    void deleteUser(Long id);
}