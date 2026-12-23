package com.admission.controller;

import com.admission.model.User;
import com.admission.service.ApplicationService;
import com.admission.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final ApplicationService applicationService;
    private final UserService userService;

    public DashboardController(ApplicationService applicationService, UserService userService) {
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/applicant")
    public String applicantDashboard(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("user", user);
        model.addAttribute("applications", applicationService.findByUser(user));
        return "dashboard/applicant";
    }
}
