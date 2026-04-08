package com.mil.dashboard.execdashboard.controller;

import com.mil.dashboard.execdashboard.dto.TaskRequestDTO;
import com.mil.dashboard.execdashboard.service.DashboardModelService;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    public static final String SESSION_FLASH_ERROR = "BDF_FLASH_ERROR";

    private final DashboardModelService dashboardModelService;

    public HomeController(DashboardModelService dashboardModelService) {
        this.dashboardModelService = dashboardModelService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model, HttpSession session) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Object flash = session.getAttribute(SESSION_FLASH_ERROR);
        if (flash instanceof String) {
            session.removeAttribute(SESSION_FLASH_ERROR);
            model.addAttribute("uiFlashError", flash);
        }

        dashboardModelService.populateHome(authentication, model, new TaskRequestDTO(), session);

        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
