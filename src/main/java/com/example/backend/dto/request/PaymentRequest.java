package com.example.backend.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {
    private Double amount;
    private String currency;
    private String paymentMethod;
    private String phoneNumber;
    private String description;
    private Long dossierId;
    private Long reservationId;
}
