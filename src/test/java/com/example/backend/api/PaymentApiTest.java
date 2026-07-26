package com.example.backend.api;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PaymentApiTest extends BaseApiTest {

    @Test
    void cashPayment_initiateThenFetch_asCitoyen() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("payer"));

        String initiateBody = """
            {"amount": 15000, "currency": "XOF", "paymentMethod": "CASH", "description": "Location salle"}
            """;

        MvcResult result = mockMvc.perform(post("/api/payments/initiate")
                        .contentType("application/json").header(AUTHORIZATION, bearer(token)).content(initiateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentMethod").value("CASH"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.reference").isNotEmpty())
                .andReturn();

        var json = objectMapper.readTree(result.getResponse().getContentAsString());
        Long paymentId = json.get("id").asLong();
        String reference = json.get("reference").asText();

        mockMvc.perform(get("/api/payments/" + paymentId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reference").value(reference));

        mockMvc.perform(get("/api/payments/reference/" + reference).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/payments/user").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void payment_withUnknownMethod_isBadRequest() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("badmethod"));
        String body = """
            {"amount": 1000, "currency": "XOF", "paymentMethod": "BITCOIN"}
            """;

        mockMvc.perform(post("/api/payments/initiate")
                        .contentType("application/json").header(AUTHORIZATION, bearer(token)).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void payment_withoutGatewayKeys_mixxYas_failsCleanly() throws Exception {
        // Aucune cle CinetPay n'est configuree en test : le paiement mobile money doit
        // echouer proprement (FAILED) plutot que planter ou etre faussement marque reussi.
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("mixxyas"));
        String body = """
            {"amount": 5000, "currency": "XOF", "paymentMethod": "MIXX_YAS", "phoneNumber": "90112233"}
            """;

        mockMvc.perform(post("/api/payments/initiate")
                        .contentType("application/json").header(AUTHORIZATION, bearer(token)).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"));
    }

    @Test
    void adminPayments_list_requiresAdminRole() throws Exception {
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("notadmin"));
        mockMvc.perform(get("/api/admin/payments").header(AUTHORIZATION, bearer(citizenToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/payments").header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());
    }
}
