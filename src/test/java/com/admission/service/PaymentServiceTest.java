package com.admission.service;

import com.admission.model.Application;
import com.admission.model.Course;
import com.admission.model.Payment;
import com.admission.repository.PaymentRepository;
import com.admission.util.ApplicationStatus;
import com.admission.util.PaymentStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private PaymentService paymentService;

    private Application application;
    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course(
                "Computer Science",
                "CS101",
                "4 Years",
                60,
                new BigDecimal("50000.00"),
                "Computer Science Course",
                "10+2"
        );

        application = new Application();
        application.setId(1L);
        application.setFullName("Test Applicant");
        application.setCourse(course);
        application.setStatus(ApplicationStatus.ACCEPTED);

        lenient().when(applicationService.findById(1L))
            .thenReturn(Optional.of(application));

        lenient().when(paymentRepository.findByApplicationId(1L))
            .thenReturn(List.of());
    }

    @Test
    void successfulPaymentShouldEnrollApplicant() {
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.processPayment(1L, "UPI");

        assertNotNull(payment);
        assertEquals(new BigDecimal("50000.00"), payment.getAmount());
        assertEquals("UPI", payment.getPaymentMethod());
        assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
        assertNotNull(payment.getTransactionId());
        assertTrue(payment.getTransactionId().startsWith("TXN-"));
        assertNotNull(payment.getPaidAt());
        assertTrue(payment.getReceiptUrl().contains(payment.getTransactionId()));

        assertEquals(ApplicationStatus.ENROLLED, application.getStatus());

        verify(paymentRepository).save(any(Payment.class));
        verify(applicationService).save(application);
    }

    @Test
    void paymentShouldFailWhenApplicationDoesNotExist() {
        when(applicationService.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(99L, "UPI")
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void paymentShouldFailForNonAcceptedApplication() {
        application.setStatus(ApplicationStatus.PENDING);

        assertThrows(
                IllegalStateException.class,
                () -> paymentService.processPayment(1L, "UPI")
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void duplicatePaymentShouldBeRejected() {
        Payment existingPayment = new Payment();
        existingPayment.setStatus(PaymentStatus.COMPLETED);

        when(paymentRepository.findByApplicationId(1L))
                .thenReturn(List.of(existingPayment));

        assertThrows(
                IllegalStateException.class,
                () -> paymentService.processPayment(1L, "UPI")
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void paymentShouldFailWhenCourseFeeIsZero() {
        course.setFee(BigDecimal.ZERO);

        assertThrows(
                IllegalStateException.class,
                () -> paymentService.processPayment(1L, "UPI")
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void paymentShouldFailWhenCourseFeeIsNull() {
        course.setFee(null);

        assertThrows(
                IllegalStateException.class,
                () -> paymentService.processPayment(1L, "UPI")
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void invalidPaymentMethodShouldBeRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(1L, "BITCOIN")
        );

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void paymentMethodShouldBeNormalized() {
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.processPayment(1L, "  card  ");

        assertEquals("CARD", payment.getPaymentMethod());
    }

    @Test
    void nullPaymentMethodShouldDefaultToOnline() {
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.processPayment(1L, null);

        assertEquals("ONLINE", payment.getPaymentMethod());
    }

    @Test
    void findByApplicationIdShouldReturnEmptyListOnError() {
        when(paymentRepository.findByApplicationId(5L))
                .thenThrow(new RuntimeException("Database error"));

        List<Payment> payments = paymentService.findByApplicationId(5L);

        assertNotNull(payments);
        assertTrue(payments.isEmpty());
    }

    @Test
    void totalCollectedShouldReturnZeroWhenRepositoryReturnsNull() {
        when(paymentRepository.totalFeesCollected()).thenReturn(null);

        assertEquals(BigDecimal.ZERO, paymentService.totalCollected());
    }

    @Test
    void totalCollectedShouldReturnRepositoryAmount() {
        BigDecimal total = new BigDecimal("75000.00");

        when(paymentRepository.totalFeesCollected()).thenReturn(total);

        assertEquals(total, paymentService.totalCollected());
    }
}