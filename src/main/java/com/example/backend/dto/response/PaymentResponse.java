package com.example.backend.dto.response;

import com.example.backend.entity.enums.PaymentMethod;
import com.example.backend.entity.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Long id;
    private String reference;
    private Double amount;
    private String currency;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String phoneNumber;
    private String transactionId;
    private String description;
    private Long dossierId;
    private Long reservationId;
    private LocalDateTime createdAt;
    private String message;
    private String nomCitoyen;
    private String referenceDossier;
    private String nomBien;
    /** URL CinetPay vers laquelle rediriger le citoyen pour finaliser un paiement mobile money/carte. */
    private String paymentUrl;
}
