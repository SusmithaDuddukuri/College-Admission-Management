
package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.Course;
import com.admission.model.User;
import com.admission.service.ApplicationService;
import com.admission.service.CourseService;
import com.admission.service.DocumentService;
import com.admission.service.UserService;
import com.admission.service.AdmissionLetterService;
import com.admission.service.PaymentService;
import com.admission.util.ApplicationStatus;

import org.springframework.security.access.AccessDeniedException;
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
    private final AdmissionLetterService admissionLetterService;
    private final PaymentService paymentService;

    public ApplicationController(
            ApplicationService applicationService,
            CourseService courseService,
            UserService userService,
            DocumentService documentService,
            AdmissionLetterService admissionLetterService,
            PaymentService paymentService) {

        this.applicationService = applicationService;
        this.courseService = courseService;
        this.userService = userService;
        this.documentService = documentService;
        this.admissionLetterService = admissionLetterService;
        this.paymentService = paymentService;
    }

    // Check whether the logged-in user is an administrator.
    private boolean isAdmin(Authentication auth) {

        return auth != null
                && auth.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Ensure applicants can access only their own applications.
    private void checkApplicationAccess(
            Application app,
            Authentication auth) {

        if (auth == null) {
            throw new AccessDeniedException(
                    "Authentication is required.");
        }

        if (isAdmin(auth)) {
            return;
        }

        if (app.getUser() == null
                || app.getUser().getEmail() == null
                || !app.getUser().getEmail().equalsIgnoreCase(auth.getName())) {

            throw new AccessDeniedException(
                    "You are not authorized to access this application.");
        }
    }

    // Display new application form
    @GetMapping("/new")
    public String createForm(Model model) {

        model.addAttribute("courses", courseService.findAll());
        model.addAttribute("application", new Application());

        return "applications/create";
    }

    // Submit application with server-side validation
    @PostMapping("/new")
    public String submit(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam(required = false) String dob,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String address,
            @RequestParam Long courseId,
            @RequestParam String qualification,
            @RequestParam Double percentage,
            @RequestParam(required = false, defaultValue = "0")
            Double extraCurricular,
            Authentication auth,
            RedirectAttributes ra) {

        try {

            // Validate full name
            if (fullName == null || fullName.isBlank()
                    || fullName.trim().length() < 2) {

                throw new IllegalArgumentException(
                        "Enter a valid full name.");
            }

            // Validate email
            if (email == null || !email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                throw new IllegalArgumentException(
                        "Enter a valid email address.");
            }

            // Validate phone number
            if (phone == null
                    || !phone.matches("^[+]?[0-9\\s-]{10,15}$")) {

                throw new IllegalArgumentException(
                        "Enter a valid phone number.");
            }

            // Validate course
            if (courseId == null) {
                throw new IllegalArgumentException(
                        "Please select a course.");
            }

            // Validate qualification
            if (qualification == null || qualification.isBlank()) {
                throw new IllegalArgumentException(
                        "Qualification is required.");
            }

            // Validate percentage
            if (percentage == null || !Double.isFinite(percentage)
                    || percentage < 0 || percentage > 100) {

                throw new IllegalArgumentException(
                        "Percentage must be between 0 and 100.");
            }

            // Validate extra-curricular score
            if (extraCurricular == null
                    || !Double.isFinite(extraCurricular)
                    || extraCurricular < 0
                    || extraCurricular > 100) {

                throw new IllegalArgumentException(
                        "Extra-curricular score must be between 0 and 100.");
            }

            // Validate date of birth
            LocalDate birthDate = null;

            if (dob != null && !dob.isBlank()) {

                birthDate = LocalDate.parse(dob);

                if (birthDate.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException(
                            "Date of birth cannot be in the future.");
                }
            }

            // Find logged-in user
            User user = userService.findByEmail(auth.getName())
                    .orElseThrow(() ->
                            new IllegalStateException("User not found."));

            // Find selected course
            Course course = courseService.findById(courseId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Course not found."));

            // Create application
            Application app = new Application();

            app.setUser(user);
            app.setCourse(course);
            app.setFullName(fullName.trim());
            app.setEmail(email.trim());
            app.setPhone(phone.trim());
            app.setDob(birthDate);
            app.setGender(gender);
            app.setAddress(address);
            app.setQualification(qualification.trim());
            app.setPercentage(percentage);
            app.setExtraCurricular(extraCurricular);

            // Save application
            Application saved = applicationService.submit(app);

            ra.addFlashAttribute(
                    "message",
                    "Application submitted successfully! ID: "
                            + saved.getId());

            return "redirect:/applications/my";

        } catch (Exception e) {

            ra.addFlashAttribute(
                    "error",
                    "Could not submit application: " + e.getMessage());

            return "redirect:/applications/new";
        }
    }

    // Display logged-in user's applications
    @GetMapping("/my")
    public String myApplications(
            Authentication auth,
            Model model) {

        User user = userService.findByEmail(auth.getName())
                .orElseThrow();

        model.addAttribute(
                "applications",
                applicationService.findByUser(user));

        return "applications/list";
    }

    // Display application details
    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            Authentication auth,
            Model model) {

        Application app = applicationService.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found: " + id));

        // Verify applicant ownership or admin access
        checkApplicationAccess(app, auth);

        model.addAttribute("applicationDetails", app);
        model.addAttribute("applicationId", id);

        model.addAttribute(
                "documents",
                documentService.findByApplicationId(id));
                
        model.addAttribute(
                "payments",
                paymentService.findByApplicationId(id));

        model.addAttribute(
                "allStatuses",
                Arrays.asList(ApplicationStatus.values()));

        model.addAttribute(
                "admissionLetter",
                admissionLetterService.findByApplicationId(id).orElse(null));

        return "applications/detail";
    }

    // Display application status
    @GetMapping("/{id}/status")
    public String status(
            @PathVariable Long id,
            Authentication auth,
            Model model) {

        Application app = applicationService.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found."));

        // Verify applicant ownership or admin access
        checkApplicationAccess(app, auth);

        model.addAttribute("application", app);

        return "applications/status";
    }

    // Update application status - ADMIN ONLY
    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status,
            Authentication auth,
            RedirectAttributes ra) {

        // Prevent applicants from changing application status
        if (!isAdmin(auth)) {
            throw new AccessDeniedException(
                    "Only administrators can update application status.");
        }

        applicationService.updateStatus(id, status);

        ra.addFlashAttribute(
                "message",
                "Status updated to " + status);

        return "redirect:/applications/" + id;
    }
}
