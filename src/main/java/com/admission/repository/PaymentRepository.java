
package com.admission.repository;

import com.admission.model.Payment;
import com.admission.util.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByApplicationId(Long applicationId);

    Optional<Payment> findFirstByApplicationIdOrderByPaidAtDesc(
            Long applicationId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p "
            + "WHERE p.status = 'COMPLETED'")
    BigDecimal totalFeesCollected();
}
