package com.example.backend.service.impl;

import com.example.backend.entity.Payment;
import com.example.backend.entity.Reservation;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.NotificationType;
import com.example.backend.entity.enums.PaymentMethod;
import com.example.backend.entity.enums.PaymentStatus;
import com.example.backend.entity.enums.ReservationStatus;
import com.example.backend.entity.enums.RoleType;
import com.example.backend.repository.DossierRepository;
import com.example.backend.repository.PaymentRepository;
import com.example.backend.repository.ReservationRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.external.CinetPayInitResult;
import com.example.backend.service.external.CinetPayService;
import com.example.backend.service.external.CinetPayStatusResult;
import com.example.backend.service.interfaces.IPaymentService;
import com.example.backend.service.interfaces.INotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements IPaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final DossierRepository dossierRepository;
    private final ReservationRepository reservationRepository;
    private final INotificationService notificationService;
    private final CinetPayService cinetPayService;

    @Override
    public Payment createPayment(Payment payment) {
        if (payment.getReference() == null || payment.getReference().isEmpty()) {
            payment.setReference("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        if (payment.getStatus() == null) {
            payment.setStatus(PaymentStatus.PENDING);
        }
        if (payment.getCurrency() == null) {
            payment.setCurrency("XOF");
        }
        String paymentUrl = payment.getPaymentUrl();
        Payment saved = paymentRepository.save(payment);
        saved.setPaymentUrl(paymentUrl);
        return saved;
    }

    @Override
    public Payment processPayment(Long paymentId, Map<String, String> paymentData) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        String transactionId = paymentData.get("transactionId");
        String status = paymentData.get("status");

        payment.setTransactionId(transactionId);

        if ("SUCCESS".equalsIgnoreCase(status)) {
            payment.setStatus(PaymentStatus.COMPLETED);
        } else if ("FAILED".equalsIgnoreCase(status)) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            payment.setStatus(PaymentStatus.PENDING);
        }

        return paymentRepository.save(payment);
    }

    @Override
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    @Override
    public Payment getPaymentByReference(String reference) {
        return paymentRepository.findByReference(reference)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    @Override
    public List<Payment> getUserPayments(Long userId) {
        return paymentRepository.findByUserId(userId);
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    public List<Payment> getDossierPayments(Long dossierId) {
        return paymentRepository.findByDossierId(dossierId);
    }

    @Override
    public List<Payment> getReservationPayments(Long reservationId) {
        return paymentRepository.findByReservationId(reservationId);
    }

    @Override
    public Payment updatePaymentStatus(Long paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        payment.setStatus(status);
        return paymentRepository.save(payment);
    }

    @Override
    public Payment initiateMixxYasPayment(String phoneNumber, Double amount, String reference, Long userId) {
        return initiateGatewayPayment(phoneNumber, amount, reference, userId,
                PaymentMethod.MIXX_YAS, "Paiement Mixx Yas", "MOBILE_MONEY");
    }

    @Override
    public Payment initiateMoovMoneyPayment(String phoneNumber, Double amount, String reference, Long userId) {
        return initiateGatewayPayment(phoneNumber, amount, reference, userId,
                PaymentMethod.MOOV_MONEY, "Paiement Moov Money", "MOBILE_MONEY");
    }

    @Override
    public Payment initiateTMoneyPayment(String phoneNumber, Double amount, String reference, Long userId) {
        return initiateGatewayPayment(phoneNumber, amount, reference, userId,
                PaymentMethod.TMONEY, "Paiement T-Money", "MOBILE_MONEY");
    }

    @Override
    public Payment initiateCardPayment(Double amount, String reference, Long userId) {
        return initiateGatewayPayment(null, amount, reference, userId,
                PaymentMethod.CARD, "Paiement par carte bancaire", "CREDIT_CARD");
    }

    @Override
    public Payment initiateCashPayment(Double amount, String reference) {
        Payment payment = Payment.builder()
                .reference(reference)
                .amount(amount)
                .currency("XOF")
                .paymentMethod(PaymentMethod.CASH)
                .status(PaymentStatus.PENDING)
                .description("Paiement en espèces à confirmer au guichet")
                .build();

        // Un paiement en espèces reste PENDING jusqu'à confirmation physique par un agent
        return paymentRepository.save(payment);
    }

    /**
     * Route commune à tous les moyens de paiement passant par CinetPay (mobile money
     * et carte). Initialise réellement la transaction auprès de CinetPay ; le paiement
     * reste PENDING jusqu'à confirmation (webhook ou vérification au retour du citoyen).
     * Si CinetPay n'est pas configuré ou injoignable, le paiement est enregistré FAILED
     * avec le motif exact, plutôt que d'être marqué comme réussi.
     */
    private Payment initiateGatewayPayment(String phoneNumber, Double amount, String reference, Long userId,
                                            PaymentMethod method, String description, String channels) {
        Payment payment = Payment.builder()
                .reference(reference)
                .amount(amount)
                .currency("XOF")
                .paymentMethod(method)
                .phoneNumber(phoneNumber)
                .status(PaymentStatus.PENDING)
                .description(description)
                .build();

        String prenom = "Citoyen";
        String nom = "Mairie de Lomé";
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                if (user.getPrenom() != null && !user.getPrenom().isBlank()) prenom = user.getPrenom();
                if (user.getNom() != null && !user.getNom().isBlank()) nom = user.getNom();
            }
        }

        try {
            CinetPayInitResult result = cinetPayService.initPayment(
                    reference, amount, description, prenom, nom, phoneNumber, channels);
            payment.setTransactionId(reference);
            payment.setPaymentUrl(result.paymentUrl());
            payment.setStatus(PaymentStatus.PENDING);
        } catch (Exception e) {
            log.error("Échec de l'initialisation du paiement {} via CinetPay", reference, e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setDescription(description + " — Échec : " + e.getMessage());
        }

        String paymentUrl = payment.getPaymentUrl();
        Payment saved = paymentRepository.save(payment);
        saved.setPaymentUrl(paymentUrl);
        return saved;
    }

    @Override
    public Payment reconcileWithGateway(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Payment not found for transaction " + transactionId));

        // Un paiement déjà finalisé (ou en espèces, non concerné par CinetPay) ne bouge plus.
        if (payment.getStatus() == PaymentStatus.COMPLETED
                || payment.getStatus() == PaymentStatus.REFUNDED
                || payment.getPaymentMethod() == PaymentMethod.CASH) {
            return payment;
        }

        CinetPayStatusResult result = cinetPayService.checkStatus(transactionId);

        PaymentStatus previousStatus = payment.getStatus();
        if (result.isAccepted()) {
            payment.setStatus(PaymentStatus.COMPLETED);
        } else if (result.isDefinitivelyFailed()) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            payment.setStatus(PaymentStatus.PENDING);
        }

        payment = paymentRepository.save(payment);

        if (payment.getStatus() == PaymentStatus.COMPLETED && payment.getReservation() != null) {
            Reservation reservation = payment.getReservation();
            reservation.setStatut(ReservationStatus.CONFIRMEE);
            reservationRepository.save(reservation);
        }

        if (previousStatus != payment.getStatus()) {
            notifierPaiement(payment.getId());
        }

        return payment;
    }

    @Override
    public boolean verifyPayment(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return payment.getStatus() == PaymentStatus.COMPLETED;
    }

    @Override
    public void notifierPaiement(Long paymentId) {
        // Rechargé dans cette transaction pour pouvoir accéder aux relations paresseuses
        // (utilisateur, dossier, réservation) sans LazyInitializationException.
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        String montant = payment.getAmount() + " " + payment.getCurrency();
        String nomCitoyen = payment.getUser() != null
                ? (payment.getUser().getPrenom() + " " + payment.getUser().getNom()).trim()
                : "Un citoyen";

        if (payment.getStatus() == PaymentStatus.COMPLETED && payment.getUser() != null) {
            notificationService.createNotification(
                    payment.getUser().getId(),
                    "Paiement réussi",
                    "Votre paiement de " + montant + " a été enregistré avec succès. Référence : " + payment.getReference(),
                    NotificationType.PAYMENT_RECEIVED,
                    "/citizen/payment"
            );
        } else if (payment.getStatus() == PaymentStatus.FAILED && payment.getUser() != null) {
            notificationService.createNotification(
                    payment.getUser().getId(),
                    "Échec du paiement",
                    "Votre paiement de " + montant + " n'a pas abouti. Référence : " + payment.getReference() + ". Vous pouvez réessayer.",
                    NotificationType.INFO,
                    "/citizen/payment"
            );
        }

        List<User> personnel = userRepository.findByRoleIn(
                Arrays.asList(RoleType.ROLE_AGENT, RoleType.ROLE_ADMIN, RoleType.ROLE_SUPER_ADMIN)
        );

        String titrePersonnel = payment.getStatus() == PaymentStatus.COMPLETED
                ? "Nouveau paiement reçu"
                : "Paiement en attente de confirmation";

        String messagePersonnel = nomCitoyen + " a effectué un paiement de " + montant
                + " via " + payment.getPaymentMethod() + ". Référence : " + payment.getReference();

        for (User membre : personnel) {
            String lienPersonnel = membre.getRole() == RoleType.ROLE_AGENT ? "/agent/dashboard" : "/admin/statistiques";
            notificationService.createNotification(
                    membre.getId(),
                    titrePersonnel,
                    messagePersonnel,
                    payment.getStatus() == PaymentStatus.COMPLETED ? NotificationType.PAYMENT_RECEIVED : NotificationType.INFO,
                    lienPersonnel
            );
        }
    }
}
