package com.admission.controller;

import com.admission.service.*;
import com.admission.util.ApplicationStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ApplicationService applicationService;
    private final CourseService courseService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final DocumentService documentService;

    public AdminController(ApplicationService applicationService,
                           CourseService courseService,
                           PaymentService paymentService,
                           UserService userService,
                           DocumentService documentService) {
        this.applicationService = applicationService;
        this.courseService = courseService;
        this.paymentService = paymentService;
        this.userService = userService;
        this.documentService = documentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalApplications", applicationService.count());
        model.addAttribute("accepted", applicationService.countByStatus(ApplicationStatus.ACCEPTED));
        model.addAttribute("pending", applicationService.countByStatus(ApplicationStatus.PENDING));
        model.addAttribute("verified", applicationService.countByStatus(ApplicationStatus.VERIFIED));
        model.addAttribute("rejected", applicationService.countByStatus(ApplicationStatus.REJECTED));
        model.addAttribute("waitlisted", applicationService.countByStatus(ApplicationStatus.WAITLISTED));
        model.addAttribute("enrolled", applicationService.countByStatus(ApplicationStatus.ENROLLED));
        model.addAttribute("totalFees", paymentService.totalCollected());
        model.addAttribute("courseCount", courseService.count());
        model.addAttribute("recentApplications", applicationService.findAll());
        model.addAttribute("unverifiedDocs", documentService.findUnverified().size());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/applications")
    public String applications(Model model) {
        model.addAttribute("applications", applicationService.findAll());
        return "applications/list";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("totalApplications", applicationService.count());
        model.addAttribute("accepted", applicationService.countByStatus(ApplicationStatus.ACCEPTED));
        model.addAttribute("pending", applicationService.countByStatus(ApplicationStatus.PENDING));
        model.addAttribute("totalFees", paymentService.totalCollected());
        model.addAttribute("courses", courseService.findAll());
        return "admin/reports";
    }
}
