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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ApplicationService applicationService;

    public PaymentService(PaymentRepository paymentRepository, ApplicationService applicationService) {
        this.paymentRepository = paymentRepository;
        this.applicationService = applicationService;
    }

    public List<Payment> findByApplicationId(Long applicationId) {
        return paymentRepository.findByApplicationId(applicationId);
    }

    public Optional<Payment> findLatestByApplication(Long applicationId) {
        return paymentRepository.findFirstByApplicationIdOrderByPaidAtDesc(applicationId);
    }

    public BigDecimal totalCollected() {
        BigDecimal total = paymentRepository.totalFeesCollected();
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Simulated payment gateway integration.
     * In production, replace with Razorpay / Stripe / PayPal callback.
     */
    @Transactional
    public Payment processPayment(Long applicationId, String paymentMethod) {
        Application app = applicationService.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (app.getStatus() != ApplicationStatus.ACCEPTED && app.getStatus() != ApplicationStatus.VERIFIED) {
            throw new IllegalStateException("Payment allowed only for Accepted/Verified applications");
        }

        Payment payment = new Payment();
        payment.setApplication(app);
        payment.setAmount(app.getCourse().getFee());
        payment.setPaymentMethod(paymentMethod != null ? paymentMethod : "ONLINE");
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());
        payment.setReceiptUrl("/payments/receipt/" + payment.getTransactionId());

        Payment saved = paymentRepository.save(payment);

        // Mark enrolled after successful payment
        app.setStatus(ApplicationStatus.ENROLLED);
        applicationService.save(app);

        return saved;
    }

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }
}
