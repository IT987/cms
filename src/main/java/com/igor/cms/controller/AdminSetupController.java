package com.igor.cms.controller;

import com.igor.cms.exception.PasswordValidationException;
import com.igor.cms.exception.TokenInvalidException;
import com.igor.cms.service.firstadmin.FirstAdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminSetupController {

    private final FirstAdminService firstAdminService;

    public AdminSetupController(FirstAdminService firstAdminService) {
        this.firstAdminService = firstAdminService;
    }

    // ======================================================
    // SHOW PAGE
    // ======================================================
    @GetMapping("/setup-admin")
    public String showSetupPage(@RequestParam(required = false) String token,
                                Model model) {

        model.addAttribute("token", token);
        return "auth/setup-password";
    }

    // ======================================================
    // HANDLE SUBMIT
    // ======================================================
    @PostMapping("/setup-admin")
    public String handleSetup(@RequestParam String token,
                               @RequestParam String password,
                               @RequestParam String confirmPassword,
                               Model model) {

        // UI VALIDATION
        if (password == null || password.isBlank()) {
            model.addAttribute("error", "Password cannot be empty");
            model.addAttribute("token", token);
            return "auth/setup-password";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match");
            model.addAttribute("token", token);
            return "auth/setup-password";
        }

        // BUSINESS LOGIC
        try {
            firstAdminService.completeSetup(token, password);
            return "redirect:/login?setupSuccess=true";
        }

        // DOMAIN ERRORS
        catch (TokenInvalidException ex) {
            model.addAttribute("error", ex.getMessage());
        }

        catch (PasswordValidationException ex) {
            model.addAttribute("error", ex.getMessage());
        }

        // SAFETY NET
        catch (Exception ex) {
            ex.printStackTrace(); // 🔥 za debug
            model.addAttribute("error", "Unexpected error occurred");
        }

        model.addAttribute("token", token);
        return "auth/setup-password";
    }
}