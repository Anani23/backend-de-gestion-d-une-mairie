package com.example.backend.controller.admin;

import com.example.backend.dto.response.PaymentResponse;
import com.example.backend.entity.Payment;
import com.example.backend.service.interfaces.IPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Vue d'ensemble de tous les paiements de la plateforme, à destination de
 * l'administration (contrairement à /api/payments/user qui ne renvoie que
 * les paiements de l'utilisateur connecté).
 */
@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final IPaymentService paymentService;

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        List<PaymentResponse> responses = paymentService.getAllPayments()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private PaymentResponse mapToResponse(Payment payment) {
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
        response.setCreatedAt(payment.getCreatedAt());

        if (payment.getUser() != null) {
            String nom = payment.getUser().getNom() != null ? payment.getUser().getNom() : "";
            String prenom = payment.getUser().getPrenom() != null ? payment.getUser().getPrenom() : "";
            response.setNomCitoyen((prenom + " " + nom).trim());
        }

        if (payment.getDossier() != null) {
            response.setDossierId(payment.getDossier().getId());
            response.setReferenceDossier(payment.getDossier().getReference());
        }

        if (payment.getReservation() != null) {
            response.setReservationId(payment.getReservation().getId());
            if (payment.getReservation().getBien() != null) {
                response.setNomBien(payment.getReservation().getBien().getNom());
            }
        }

        return response;
    }
}
