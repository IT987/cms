package com.igor.cms.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.igor.cms.dto.UserCreateDTO;
import com.igor.cms.dto.UserResponseDTO;
import com.igor.cms.dto.UserUpdateDTO;
import com.igor.cms.model.enums.Role;
import com.igor.cms.service.email.EmailService;
import com.igor.cms.service.user.UserService;

@Controller
@RequestMapping("/admin/users")
public class UserController {

    private final UserService userService;
    private final EmailService emailService;

    public UserController(UserService userService,
                            EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    // =========================
    // LIST USERS
    // =========================
    @GetMapping
    public String getAllUsers(Model model, Authentication auth) {

        List<UserResponseDTO> users = userService.getAllUsers();
        UserResponseDTO currentUser = userService.getUserByEmail(auth.getName());

        model.addAttribute("users", users);
        model.addAttribute("currentUser", currentUser);

        return "admin/users";
    }

    // =========================
    // CREATE FORM
    // =========================
    @GetMapping("/add")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new UserCreateDTO());
        return "admin/add-user";
    }

    // =========================
    // CREATE USER
    // =========================
    @PostMapping("/add")
    public String createUser(@ModelAttribute UserCreateDTO dto,
                             RedirectAttributes redirectAttributes) {

        UserResponseDTO created = userService.createUser(dto);

        emailService.sendSimpleEmail(
                created.getEmail(),
                "Account created",
                "Your account has been created successfully."
        );

        // ✅ SUCCESS MESSAGE (flash)
        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User created successfully!"
        );

        return "redirect:/admin/users";
    }

    // =========================
    // EDIT FORM
    // =========================
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {

        UserResponseDTO user = userService.getUserById(id);
        model.addAttribute("user", user);

        return "admin/edit-user";
    }

    // =========================
    // UPDATE USER
    // =========================
    @PostMapping("/edit/{id}")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute UserUpdateDTO dto,
                             RedirectAttributes redirectAttributes) {

        userService.updateUser(id, dto);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User updated successfully!"
        );

        return "redirect:/admin/users";
    }

    // =========================
    // DELETE USER
    // =========================
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {

        UserResponseDTO current = userService.getUserByEmail(auth.getName());

        if (current.getId().equals(id)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You cannot delete yourself"
            );
            return "redirect:/admin/users";
        }

        userService.deleteUser(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User deleted successfully!"
        );

        return "redirect:/admin/users";
    }

    // =========================
    // TOGGLE ENABLE
    // =========================
    @PostMapping("/toggle/{id}")
    public String toggleUser(@PathVariable Long id,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {

        UserResponseDTO current = userService.getUserByEmail(auth.getName());

        if (current.getId().equals(id)) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You cannot disable yourself"
            );
            return "redirect:/admin/users";
        }

        userService.toggleUserEnabled(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "User status updated!"
        );

        return "redirect:/admin/users";
    }

    // =========================
    // FILTER BY ROLE
    // =========================
    @GetMapping("/role/{role}")
    public String getByRole(@PathVariable Role role,
                            Model model,
                            Authentication auth) {

        List<UserResponseDTO> users = userService.getUsersByRole(role);
        UserResponseDTO currentUser = userService.getUserByEmail(auth.getName());

        model.addAttribute("users", users);
        model.addAttribute("currentUser", currentUser);

        return "admin/users";
    }
}