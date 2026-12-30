
package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.Payment;
import com.admission.service.ApplicationService;
import com.admission.service.PaymentService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final ApplicationService applicationService;

    public PaymentController(
            PaymentService paymentService,
            ApplicationService applicationService) {

        this.paymentService = paymentService;
        this.applicationService = applicationService;
    }

    private boolean isAdmin(Authentication authentication) {

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private Application getAuthorizedApplication(
            Long applicationId,
            Authentication authentication) {

        if (authentication == null) {
            throw new AccessDeniedException(
                    "Authentication is required.");
        }

        Application app = applicationService.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found."));

        if (isAdmin(authentication)) {
            return app;
        }

        if (app.getUser() == null
                || app.getUser().getEmail() == null
                || !app.getUser().getEmail()
                .equalsIgnoreCase(authentication.getName())) {

            throw new AccessDeniedException(
                    "You are not authorized to access this application.");
        }

        return app;
    }

    @GetMapping("/pay/{applicationId}")
    public String payForm(
            @PathVariable Long applicationId,
            Model model,
            Authentication authentication,
            RedirectAttributes ra) {

        try {

            Application app = getAuthorizedApplication(
                    applicationId, authentication);

            model.addAttribute("paymentApplication", app);

            model.addAttribute(
                    "payments",
                    paymentService.findByApplicationId(applicationId));

            return "payments/pay";

        } catch (Exception e) {

            ra.addFlashAttribute("error", e.getMessage());

            return "redirect:/applications/my";
        }
    }

    @PostMapping("/pay/{applicationId}")
    public String process(
            @PathVariable Long applicationId,
            @RequestParam(defaultValue = "ONLINE")
            String paymentMethod,
            Authentication authentication,
            RedirectAttributes ra) {

        try {

            getAuthorizedApplication(
                    applicationId, authentication);

            Payment payment = paymentService.processPayment(
                    applicationId, paymentMethod);

            // Open the receipt immediately after successful payment.
            return "redirect:/payments/receipt/"
                    + payment.getTransactionId();

        } catch (Exception e) {

            ra.addFlashAttribute("error", e.getMessage());

            return "redirect:/payments/pay/" + applicationId;
        }
    }

    @GetMapping("/receipt/{transactionId}")
    public String receipt(
            @PathVariable String transactionId,
            Authentication authentication,
            Model model) {

        if (authentication == null) {
            throw new AccessDeniedException(
                    "Authentication is required.");
        }

        Payment payment = paymentService.findAll()
                .stream()
                .filter(p -> transactionId.equals(
                        p.getTransactionId()))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment receipt not found."));

        Application app = payment.getApplication();

        if (!isAdmin(authentication)) {

            if (app == null
                    || app.getUser() == null
                    || app.getUser().getEmail() == null
                    || !app.getUser().getEmail()
                    .equalsIgnoreCase(authentication.getName())) {

                throw new AccessDeniedException(
                        "You are not authorized to view this receipt.");
            }
        }

        model.addAttribute("payment", payment);

        return "payments/receipt";
    }

    @GetMapping
    public String list(
            Authentication authentication,
            Model model) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only administrators can view all payments.");
        }

        model.addAttribute(
                "payments",
                paymentService.findAll());

        return "payments/list";
    }
}
