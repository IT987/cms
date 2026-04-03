package com.igor.cms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.igor.cms.service.password.PasswordService;

@Controller
public class AuthController {

    private final PasswordService passwordService;

    public AuthController(PasswordService passwordService) {
        this.passwordService = passwordService;
    }

    // =========================
    // LOGIN
    // =========================
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    // =========================
    // FORGOT PASSWORD
    // =========================
    @GetMapping("/forgot-password")
    public String forgotPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgot(@RequestParam String email, Model model) {
        passwordService.createResetToken(email);
        model.addAttribute("message", "If account exists, email sent.");
        return "auth/forgot-password";
    }

    // =========================
    // RESET PASSWORD PAGE
    // =========================
    @GetMapping("/reset-password")
    public String resetPage(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    // =========================
    // RESET PASSWORD ACTION
    // =========================
    @PostMapping("/reset-password")
    public String reset(@RequestParam String token,
                        @RequestParam String password,
                        @RequestParam String confirmPassword,
                        Model model) {

        try {
            passwordService.resetPassword(token, password, confirmPassword);
            return "redirect:/login?resetSuccess";

        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("token", token);
            return "auth/reset-password";
        }
    }
}