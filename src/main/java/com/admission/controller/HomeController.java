package com.admission.controller;

import com.admission.model.User;
import com.admission.service.CourseService;
import com.admission.service.UserService;
import com.admission.util.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CourseService courseService;
    private final UserService userService;

    public HomeController(CourseService courseService, UserService userService) {
        this.courseService = courseService;
        this.userService = userService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("courses", courseService.findAll());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth == null) return "redirect:/login";
        User user = userService.findByEmail(auth.getName()).orElse(null);
        if (user != null && user.getRole() == UserRole.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/dashboard/applicant";
    }
}
