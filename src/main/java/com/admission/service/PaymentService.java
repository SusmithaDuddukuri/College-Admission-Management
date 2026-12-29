
package com.admission.service;

import com.admission.model.Application;
import com.admission.model.Payment;
import com.admission.repository.PaymentRepository;
import com.admission.util.ApplicationStatus;
import com.admission.util.PaymentStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ApplicationService applicationService;

    public PaymentService(PaymentRepository paymentRepository,
                          ApplicationService applicationService) {
        this.paymentRepository = paymentRepository;
        this.applicationService = applicationService;
    }

    public List<Payment> findByApplicationId(Long applicationId) {
        try {
            return paymentRepository.findByApplicationId(applicationId);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public Optional<Payment> findLatestByApplication(Long applicationId) {
        return paymentRepository.findFirstByApplicationIdOrderByPaidAtDesc(applicationId);
    }

    public BigDecimal totalCollected() {
        try {
            BigDecimal total = paymentRepository.totalFeesCollected();
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    @Transactional
    public Payment processPayment(Long applicationId, String paymentMethod) {

        Application app = applicationService.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found"));

        if (app.getStatus() != ApplicationStatus.ACCEPTED) {
            throw new IllegalStateException(
                    "Payment is allowed only for accepted applications");
        }

        boolean alreadyPaid = paymentRepository.findByApplicationId(applicationId)
                .stream()
                .anyMatch(payment -> payment.getStatus() == PaymentStatus.COMPLETED);

        if (alreadyPaid) {
            throw new IllegalStateException(
                    "Payment has already been completed for this application");
        }

        if (app.getCourse() == null || app.getCourse().getFee() == null
                || app.getCourse().getFee().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Invalid course fee");
        }

        String method = paymentMethod != null
                ? paymentMethod.trim().toUpperCase()
                : "ONLINE";

        if (!method.equals("ONLINE")
                && !method.equals("UPI")
                && !method.equals("CARD")
                && !method.equals("NET_BANKING")) {
            throw new IllegalArgumentException("Invalid payment method");
        }

        Payment payment = new Payment();
        payment.setApplication(app);
        payment.setAmount(app.getCourse().getFee());
        payment.setPaymentMethod(method);
        payment.setTransactionId(
                "TXN-" + UUID.randomUUID()
                        .toString().substring(0, 12).toUpperCase());
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());
        payment.setReceiptUrl(
                "/payments/receipt/" + payment.getTransactionId());

        Payment saved = paymentRepository.save(payment);

        app.setStatus(ApplicationStatus.ENROLLED);
        applicationService.save(app);

        return saved;
    }

    public List<Payment> findAll() {
        try {
            return paymentRepository.findAll();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
