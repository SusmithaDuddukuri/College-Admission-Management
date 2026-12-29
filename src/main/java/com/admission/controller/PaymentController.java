
package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.Payment;
import com.admission.service.ApplicationService;
import com.admission.service.PaymentService;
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

    public PaymentController(PaymentService paymentService,
                             ApplicationService applicationService) {
        this.paymentService = paymentService;
        this.applicationService = applicationService;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private Application getAuthorizedApplication(
            Long applicationId, Authentication authentication) {

        Application app = applicationService.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found"));

        boolean admin = isAdmin(authentication);

        if (!admin && (app.getUser() == null
                || !app.getUser().getEmail().equalsIgnoreCase(
                        authentication.getName()))) {
            throw new SecurityException(
                    "You are not authorized to access this application");
        }

        return app;
    }

    @GetMapping("/pay/{applicationId}")
    public String payForm(@PathVariable Long applicationId,
                          Model model,
                          Authentication authentication,
                          RedirectAttributes ra) {
        try {
            Application app = getAuthorizedApplication(
                    applicationId, authentication);

            model.addAttribute("application", app);
            model.addAttribute("payments",
                    paymentService.findByApplicationId(applicationId));

            return "payments/pay";

        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/applications/my";
        }
    }

    @PostMapping("/pay/{applicationId}")
    public String process(@PathVariable Long applicationId,
                          @RequestParam(defaultValue = "ONLINE")
                          String paymentMethod,
                          Authentication authentication,
                          RedirectAttributes ra) {
        try {
            getAuthorizedApplication(applicationId, authentication);

            Payment payment = paymentService.processPayment(
                    applicationId, paymentMethod);

            ra.addFlashAttribute("message",
                    "Payment successful! Transaction: "
                            + payment.getTransactionId());

        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/payments/pay/" + applicationId;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("payments", paymentService.findAll());
        return "payments/list";
    }
}
