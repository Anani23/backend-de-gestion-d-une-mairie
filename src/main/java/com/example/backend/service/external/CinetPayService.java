package com.example.backend.service.external;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Client HTTP réel vers l'API "Checkout" de CinetPay (v2), agrégateur de paiement
 * couvrant Mixx Yas, Flooz/Moov Money, T-Money et carte bancaire pour le Togo.
 * Documentation marchand : https://cinetpay.com (rubrique Intégration).
 *
 * Aucune simulation ici : tant que cinetpay.api-key / cinetpay.site-id ne sont pas
 * renseignés (compte marchand CinetPay), initPayment() lève une IllegalStateException
 * explicite plutôt que de fabriquer un faux succès.
 */
@Slf4j
@Service
public class CinetPayService {

    private final RestTemplate restTemplate;

    @Value("${cinetpay.api-key}")
    private String apiKey;

    @Value("${cinetpay.site-id}")
    private String siteId;

    @Value("${cinetpay.base-url}")
    private String baseUrl;

    @Value("${cinetpay.notify-url}")
    private String notifyUrl;

    @Value("${cinetpay.return-url}")
    private String returnUrl;

    public CinetPayService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank() && siteId != null && !siteId.isBlank();
    }

    /**
     * Initialise une transaction auprès de CinetPay et renvoie l'URL de la page de
     * paiement hébergée vers laquelle rediriger le citoyen (choix de l'opérateur,
     * saisie OTP, etc. gérés par CinetPay lui-même).
     *
     * @param channels "MOBILE_MONEY", "CREDIT_CARD" ou "ALL"
     */
    public CinetPayInitResult initPayment(String transactionId, Double amount, String description,
                                           String customerName, String customerSurname,
                                           String customerPhone, String channels) {
        if (!isConfigured()) {
            throw new IllegalStateException(
                    "Passerelle de paiement CinetPay non configurée : renseignez cinetpay.api-key et " +
                    "cinetpay.site-id (variables d'environnement CINETPAY_API_KEY / CINETPAY_SITE_ID) " +
                    "avec les identifiants de votre compte marchand CinetPay."
            );
        }

        Map<String, Object> body = new HashMap<>();
        body.put("apikey", apiKey);
        body.put("site_id", siteId);
        body.put("transaction_id", transactionId);
        // CinetPay attend un montant entier pour le XOF (pas de centimes)
        body.put("amount", (int) Math.round(amount));
        body.put("currency", "XOF");
        body.put("description", description != null && !description.isBlank() ? description : "Paiement Mairie de Lomé");
        body.put("customer_name", customerName != null ? customerName : "Citoyen");
        body.put("customer_surname", customerSurname != null ? customerSurname : "Mairie");
        body.put("customer_phone_number", customerPhone);
        body.put("customer_country", "TG");
        body.put("notify_url", notifyUrl);
        body.put("return_url", returnUrl + "?transactionId=" + transactionId);
        body.put("channels", channels);
        body.put("lang", "fr");

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(baseUrl + "/payment", body, Map.class);

            if (response == null) {
                throw new RestClientException("Réponse vide de CinetPay");
            }

            String code = String.valueOf(response.get("code"));
            if (!"201".equals(code)) {
                log.warn("Échec initialisation CinetPay (code={}) : {}", code, response.get("description"));
                throw new RuntimeException("CinetPay a refusé la transaction : " + response.get("description"));
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            if (data == null) {
                throw new RuntimeException("Réponse CinetPay inattendue : champ 'data' manquant");
            }

            return new CinetPayInitResult(
                    String.valueOf(data.get("payment_token")),
                    String.valueOf(data.get("payment_url"))
            );
        } catch (RestClientException e) {
            log.error("Erreur réseau lors de l'appel à CinetPay", e);
            throw new RuntimeException("Impossible de joindre la passerelle de paiement CinetPay : " + e.getMessage(), e);
        }
    }

    /**
     * Interroge CinetPay pour connaître le statut réel et définitif d'une transaction.
     * Ne jamais faire confiance uniquement au webhook ou au retour navigateur : toujours
     * revérifier via cet appel avant de considérer un paiement comme acquis.
     */
    public CinetPayStatusResult checkStatus(String transactionId) {
        if (!isConfigured()) {
            throw new IllegalStateException("Passerelle de paiement CinetPay non configurée.");
        }

        Map<String, Object> body = new HashMap<>();
        body.put("apikey", apiKey);
        body.put("site_id", siteId);
        body.put("transaction_id", transactionId);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(baseUrl + "/payment/check", body, Map.class);

            if (response == null) {
                throw new RestClientException("Réponse vide de CinetPay");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.get("data");
            if (data == null) {
                log.warn("Vérification CinetPay sans donnée pour transaction {} : {}", transactionId, response.get("description"));
                return new CinetPayStatusResult("PENDING", null, null);
            }

            return new CinetPayStatusResult(
                    String.valueOf(data.get("status")),
                    data.get("operator_id") != null ? String.valueOf(data.get("operator_id")) : null,
                    data.get("payment_method") != null ? String.valueOf(data.get("payment_method")) : null
            );
        } catch (RestClientException e) {
            log.error("Erreur réseau lors de la vérification CinetPay pour {}", transactionId, e);
            throw new RuntimeException("Impossible de vérifier le statut auprès de CinetPay : " + e.getMessage(), e);
        }
    }
}
