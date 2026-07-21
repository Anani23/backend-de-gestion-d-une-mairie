package com.example.backend.controller;

import com.example.backend.dto.request.PaymentRequest;
import com.example.backend.dto.response.PaymentResponse;
import com.example.backend.entity.Payment;
import com.example.backend.entity.Reservation;
import com.example.backend.entity.enums.PaymentStatus;
import com.example.backend.entity.enums.ReservationStatus;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.DossierRepository;
import com.example.backend.repository.ReservationRepository;
import com.example.backend.security.UserPrincipal;
import com.example.backend.service.interfaces.IPaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final IPaymentService paymentService;
    private final ReservationRepository reservationRepository;
    private final DossierRepository dossierRepository;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentResponse> initiatePayment(
            @RequestBody PaymentRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        Payment payment;
        String reference = "PAY-" + System.currentTimeMillis();
        String method = request.getPaymentMethod();
        Long userId = userPrincipal != null ? userPrincipal.getId() : null;

        if ("MIXX_YAS".equalsIgnoreCase(method)) {
            payment = paymentService.initiateMixxYasPayment(
                    request.getPhoneNumber(), request.getAmount(), reference, userId);
        } else if ("MOOV_MONEY".equalsIgnoreCase(method)) {
            payment = paymentService.initiateMoovMoneyPayment(
                    request.getPhoneNumber(), request.getAmount(), reference, userId);
        } else if ("TMONEY".equalsIgnoreCase(method)) {
            payment = paymentService.initiateTMoneyPayment(
                    request.getPhoneNumber(), request.getAmount(), reference, userId);
        } else if ("CASH".equalsIgnoreCase(method)) {
            payment = paymentService.initiateCashPayment(request.getAmount(), reference);
        } else if ("CARD".equalsIgnoreCase(method)) {
            payment = paymentService.initiateCardPayment(request.getAmount(), reference, userId);
        } else {
            return ResponseEntity.badRequest().build();
        }

        String paymentUrl = payment.getPaymentUrl();
        payment.setUser(userPrincipalToUser(userPrincipal));
        // Ne pas écraser le motif d'échec CinetPay déjà posé dans la description
        if (payment.getStatus() != PaymentStatus.FAILED) {
            payment.setDescription(request.getDescription());
        }

        if (request.getReservationId() != null) {
            Reservation reservation = reservationRepository.findById(request.getReservationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable : " + request.getReservationId()));
            payment.setReservation(reservation);
        }
        if (request.getDossierId() != null) {
            payment.setDossier(dossierRepository.findById(request.getDossierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + request.getDossierId())));
        }

        payment = paymentService.createPayment(payment);
        payment.setPaymentUrl(paymentUrl);

        if (payment.getReservation() != null && payment.getStatus() == PaymentStatus.COMPLETED) {
            Reservation reservation = payment.getReservation();
            reservation.setStatut(ReservationStatus.CONFIRMEE);
            reservationRepository.save(reservation);
        }

        paymentService.notifierPaiement(payment.getId());

        String message = switch (payment.getStatus()) {
            case COMPLETED -> "Paiement confirmé avec succès";
            case FAILED -> "Échec de l'initialisation du paiement";
            default -> payment.getPaymentUrl() != null
                    ? "Redirection vers la passerelle de paiement requise"
                    : "Paiement en attente de confirmation";
        };

        return ResponseEntity.ok(mapToResponse(payment, message));
    }

    /**
     * Appelé par CinetPay en arrière-plan (notify_url) pour confirmer une transaction.
     * Ne fait jamais confiance au contenu du webhook : revérifie systématiquement le
     * statut auprès de CinetPay avant de mettre à jour le paiement.
     */
    @PostMapping("/webhook/cinetpay")
    public ResponseEntity<String> webhookCinetPay(@RequestParam Map<String, String> params) {
        String transactionId = params.getOrDefault("cpm_trans_id", params.get("transaction_id"));
        log.info("Webhook CinetPay reçu pour la transaction {}", transactionId);

        if (transactionId != null && !transactionId.isBlank()) {
            try {
                paymentService.reconcileWithGateway(transactionId);
            } catch (Exception e) {
                log.error("Échec de réconciliation du paiement {} depuis le webhook CinetPay", transactionId, e);
            }
        }
        return ResponseEntity.ok("OK");
    }

    /**
     * Appelé par le frontend lorsque le citoyen revient de la page de paiement CinetPay
     * (return_url). Revérifie le statut réel auprès de CinetPay et renvoie le paiement
     * à jour, sans attendre le webhook.
     */
    @GetMapping("/statut/{transactionId}")
    public ResponseEntity<PaymentResponse> statutPaiement(@PathVariable String transactionId) {
        Payment payment = paymentService.reconcileWithGateway(transactionId);
        return ResponseEntity.ok(mapToResponse(payment, null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable Long id) {
        Payment payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(mapToResponse(payment, null));
    }

    @GetMapping("/reference/{reference}")
    public ResponseEntity<PaymentResponse> getPaymentByReference(@PathVariable String reference) {
        Payment payment = paymentService.getPaymentByReference(reference);
        return ResponseEntity.ok(mapToResponse(payment, null));
    }

    @GetMapping("/user")
    public ResponseEntity<List<PaymentResponse>> getUserPayments(
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {
        List<Payment> payments = paymentService.getUserPayments(userPrincipal.getId());
        List<PaymentResponse> responses = payments.stream()
                .map(p -> mapToResponse(p, null))
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/dossier/{dossierId}")
    public ResponseEntity<List<PaymentResponse>> getDossierPayments(@PathVariable Long dossierId) {
        List<Payment> payments = paymentService.getDossierPayments(dossierId);
        List<PaymentResponse> responses = payments.stream()
                .map(p -> mapToResponse(p, null))
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<List<PaymentResponse>> getReservationPayments(@PathVariable Long reservationId) {
        List<Payment> payments = paymentService.getReservationPayments(reservationId);
        List<PaymentResponse> responses = payments.stream()
                .map(p -> mapToResponse(p, null))
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/verify/{transactionId}")
    public ResponseEntity<Boolean> verifyPayment(@PathVariable String transactionId) {
        boolean isValid = paymentService.verifyPayment(transactionId);
        return ResponseEntity.ok(isValid);
    }

    private PaymentResponse mapToResponse(Payment payment, String message) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setReference(payment.getReference());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setPhoneNumber(payment.getPhoneNumber());
        response.setTransactionId(payment.getTransactionId());
        response.setDescription(payment.getDescription());
        response.setDossierId(payment.getDossier() != null ? payment.getDossier().getId() : null);
        response.setReservationId(payment.getReservation() != null ? payment.getReservation().getId() : null);
        response.setCreatedAt(payment.getCreatedAt());
        response.setMessage(message);
        response.setPaymentUrl(payment.getPaymentUrl());
        return response;
    }

    private com.example.backend.entity.User userPrincipalToUser(UserPrincipal userPrincipal) {
        com.example.backend.entity.User user = new com.example.backend.entity.User();
        user.setId(userPrincipal.getId());
        return user;
    }
}
