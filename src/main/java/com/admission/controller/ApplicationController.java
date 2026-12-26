package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.Course;
import com.admission.model.User;
import com.admission.service.ApplicationService;
import com.admission.service.CourseService;
import com.admission.service.DocumentService;
import com.admission.service.UserService;
import com.admission.util.ApplicationStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;

@Controller
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final CourseService courseService;
    private final UserService userService;
    private final DocumentService documentService;

    public ApplicationController(ApplicationService applicationService,
                                 CourseService courseService,
                                 UserService userService,
                                 DocumentService documentService) {
        this.applicationService = applicationService;
        this.courseService = courseService;
        this.userService = userService;
        this.documentService = documentService;
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("application", new Application());
        return "applications/create";
    }

    @PostMapping("/new")
    public String submit(@RequestParam String fullName,
                         @RequestParam String email,
                         @RequestParam String phone,
                         @RequestParam(required = false) String dob,
                         @RequestParam(required = false) String gender,
                         @RequestParam(required = false) String address,
                         @RequestParam Long courseId,
                         @RequestParam String qualification,
                         @RequestParam Double percentage,
                         @RequestParam(required = false, defaultValue = "0") Double extraCurricular,
                         Authentication auth,
                         RedirectAttributes ra) {
        try {
            User user = userService.findByEmail(auth.getName())
                    .orElseThrow(() -> new IllegalStateException("User not found"));
            Course course = courseService.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Course not found"));

            Application app = new Application();
            app.setUser(user);
            app.setCourse(course);
            app.setFullName(fullName);
            app.setEmail(email);
            app.setPhone(phone);
            if (dob != null && !dob.isBlank()) {
                app.setDob(LocalDate.parse(dob));
            }
            app.setGender(gender);
            app.setAddress(address);
            app.setQualification(qualification);
            app.setPercentage(percentage);
            app.setExtraCurricular(extraCurricular != null ? extraCurricular : 0.0);

            Application saved = applicationService.submit(app);
            ra.addFlashAttribute("message", "Application submitted successfully! ID: " + saved.getId());
            return "redirect:/applications/my";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Could not submit application: " + e.getMessage());
            return "redirect:/applications/new";
        }
    }

    @GetMapping("/my")
    public String myApplications(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("applications", applicationService.findByUser(user));
        return "applications/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Application app = applicationService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found: " + id));
        model.addAttribute("application", app);
        model.addAttribute("applicationId", id);
        model.addAttribute("documents", documentService.findByApplicationId(id));
        model.addAttribute("allStatuses", Arrays.asList(ApplicationStatus.values()));
        return "applications/detail";
    }

    @GetMapping("/{id}/status")
    public String status(@PathVariable Long id, Model model) {
        Application app = applicationService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        model.addAttribute("application", app);
        return "applications/status";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam ApplicationStatus status,
                               RedirectAttributes ra) {
        applicationService.updateStatus(id, status);
        ra.addFlashAttribute("message", "Status updated to " + status);
        return "redirect:/applications/" + id;
    }
}