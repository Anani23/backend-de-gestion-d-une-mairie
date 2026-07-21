package com.example.backend.service.interfaces;

import com.example.backend.entity.Payment;
import com.example.backend.entity.enums.PaymentMethod;
import com.example.backend.entity.enums.PaymentStatus;

import java.util.List;
import java.util.Map;

public interface IPaymentService {
    Payment createPayment(Payment payment);
    Payment processPayment(Long paymentId, Map<String, String> paymentData);
    Payment getPaymentById(Long id);
    Payment getPaymentByReference(String reference);
    List<Payment> getUserPayments(Long userId);
    List<Payment> getAllPayments();
    List<Payment> getDossierPayments(Long dossierId);
    List<Payment> getReservationPayments(Long reservationId);
    Payment updatePaymentStatus(Long paymentId, PaymentStatus status);
    Payment initiateMixxYasPayment(String phoneNumber, Double amount, String reference, Long userId);
    Payment initiateMoovMoneyPayment(String phoneNumber, Double amount, String reference, Long userId);
    Payment initiateTMoneyPayment(String phoneNumber, Double amount, String reference, Long userId);
    Payment initiateCashPayment(Double amount, String reference);
    Payment initiateCardPayment(Double amount, String reference, Long userId);
    boolean verifyPayment(String transactionId);

    /**
     * Interroge CinetPay pour connaître le statut réel d'une transaction, met à jour
     * le paiement en base en conséquence (COMPLETED/FAILED/PENDING) et confirme la
     * réservation liée le cas échéant. Appelée par le webhook CinetPay et par le
     * retour navigateur du citoyen.
     */
    Payment reconcileWithGateway(String transactionId);

    /**
     * Notifie le citoyen (paiement confirmé) et le personnel (agents/admins)
     * qu'un paiement vient d'être enregistré. Doit être appelée après que le
     * paiement a été entièrement rattaché (utilisateur, dossier/réservation).
     */
    void notifierPaiement(Long paymentId);
}
