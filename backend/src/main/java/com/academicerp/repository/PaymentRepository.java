package com.academicerp.repository;

import com.academicerp.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Database access for the payments table. */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Used for students: the payment is returned ONLY if its bill belongs to this student.
    Optional<Payment> findByPaymentIdAndBill_Student_StudentId(Long paymentId, Long studentId);

    boolean existsByTransactionReferenceIgnoreCase(String transactionReference);

    // Complete payment history for the Admin, newest first
    List<Payment> findAllByOrderByPaymentDateDescPaymentIdDesc();
}
