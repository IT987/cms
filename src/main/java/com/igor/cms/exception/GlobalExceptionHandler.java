package com.igor.cms.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "auth/forgot-password";
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public String handleEmailExists(EmailAlreadyExistsException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "auth/register";
    }

    @ExceptionHandler(PasswordValidationException.class)
    public String handlePasswordValidation(PasswordValidationException ex, Model model) {
    	System.out.println("MVC HANDLER HIT: " + ex.getMessage()); // 🔥 DEBUG

        model.addAttribute("error", ex.getMessage());
        return "auth/reset-password";
    }

    @ExceptionHandler(TokenInvalidException.class)
    public String handleTokenInvalid(TokenInvalidException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        return "auth/forgot-password";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        model.addAttribute("error", "Something went wrong. Please try again.");
        return "error/general";
    }
}