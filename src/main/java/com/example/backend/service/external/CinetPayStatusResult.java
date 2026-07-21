package com.example.backend.service.external;

/**
 * status attend une des valeurs renvoyées par CinetPay :
 * ACCEPTED, REFUSED, CANCELLED, PENDING (ou WAITING_CUSTOMER_ACTION selon le canal).
 */
public record CinetPayStatusResult(String status, String operatorId, String paymentMethod) {

    public boolean isAccepted() {
        return "ACCEPTED".equalsIgnoreCase(status);
    }

    public boolean isDefinitivelyFailed() {
        return "REFUSED".equalsIgnoreCase(status) || "CANCELLED".equalsIgnoreCase(status);
    }
}
