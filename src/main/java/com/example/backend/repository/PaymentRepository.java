package com.example.backend.repository;

import com.example.backend.entity.Payment;
import com.example.backend.entity.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByReference(String reference);
    List<Payment> findByUserId(Long userId);
    List<Payment> findByDossierId(Long dossierId);
    List<Payment> findByReservationId(Long reservationId);
    List<Payment> findByStatus(PaymentStatus status);
    Optional<Payment> findByTransactionId(String transactionId);
}
