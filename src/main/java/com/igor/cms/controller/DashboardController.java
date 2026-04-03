package com.igor.cms.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.igor.cms.security.CustomUserDetails;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Model model,
                            @AuthenticationPrincipal CustomUserDetails user) {

        model.addAttribute("currentUser", user);

        return "dashboard";
    }
}