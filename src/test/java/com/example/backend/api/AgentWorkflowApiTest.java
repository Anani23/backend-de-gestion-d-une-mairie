package com.example.backend.api;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cote agent : traitement des dossiers et agenda des reservations.
 */
class AgentWorkflowApiTest extends BaseApiTest {

    @Test
    void dossier_workflow_agentProcessesCitizenSubmission() throws Exception {
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("agent-flow-citoyen"));
        String agentToken = registerAndLogin("ROLE_AGENT", uniqueEmail("agent-flow-agent"));

        String requestJson = """
            {"typePrestation":"CERTIFICAT_RESIDENCE","description":"Demande a traiter","details":{}}
            """;
        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", requestJson.getBytes());

        MvcResult createResult = mockMvc.perform(multipart("/api/citoyen/dossiers")
                        .file(requestPart)
                        .header(AUTHORIZATION, bearer(citizenToken)))
                .andExpect(status().isCreated())
                .andReturn();

        var created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        Long dossierId = created.get("id").asLong();
        String reference = created.get("reference").asText();

        mockMvc.perform(get("/api/agent/dossiers/flux-travail").header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/agent/dossiers/tous").header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/agent/dossiers/recherche").param("reference", reference).header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dossierId));

        String statutBody = """
            {"statut": "VALIDE", "commentaire": "Dossier complet"}
            """;
        mockMvc.perform(patch("/api/agent/dossiers/" + dossierId + "/statut")
                        .contentType("application/json").header(AUTHORIZATION, bearer(agentToken)).content(statutBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDE"));
    }

    @Test
    void dossier_flowEndpoints_rejectCitizenToken() throws Exception {
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("agent-flow-reject"));
        mockMvc.perform(get("/api/agent/dossiers/flux-travail").header(AUTHORIZATION, bearer(citizenToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void agenda_listAndFilterAndUpdateReservationStatus() throws Exception {
        String agentToken = registerAndLogin("ROLE_AGENT", uniqueEmail("agenda-agent"));
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("agenda-citoyen"));

        // categorie + bien necessaires pour creer une reservation
        String categorieJson = """
            {"nom":"Cat Agenda %d","description":"x","type":"biens","parentId":null}
            """.formatted(System.nanoTime());
        MockMultipartFile part = new MockMultipartFile("categorie", "", "application/json", categorieJson.getBytes());
        MvcResult catResult = mockMvc.perform(multipart("/api/categories").file(part).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk()).andReturn();
        Long categorieId = objectMapper.readTree(catResult.getResponse().getContentAsString()).get("id").asLong();

        String bienJson = """
            {"nom":"Salle agenda","description":"x","localisation":"Lome","prixLocation":5000,"disponible":true,"moyensPaiement":"CASH","categorieId":%d}
            """.formatted(categorieId);
        MvcResult bienResult = mockMvc.perform(post("/api/admin/patrimoine/biens")
                        .contentType("application/json").header(AUTHORIZATION, bearer(adminToken())).content(bienJson))
                .andExpect(status().isOk()).andReturn();
        Long bienId = objectMapper.readTree(bienResult.getResponse().getContentAsString()).get("id").asLong();

        String reservationBody = """
            {"bienId": %d, "dateDebut": "2027-03-01T10:00:00", "dateFin": "2027-03-01T12:00:00", "motif": "Reunion"}
            """.formatted(bienId);
        MvcResult resaResult = mockMvc.perform(post("/api/citoyen/reservations")
                        .contentType("application/json").header(AUTHORIZATION, bearer(citizenToken)).content(reservationBody))
                .andExpect(status().isCreated()).andReturn();
        Long reservationId = objectMapper.readTree(resaResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/agent/agenda/reservations").header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/agent/agenda/reservations/status/EN_ATTENTE").header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/agent/agenda/reservations/" + reservationId + "/status")
                        .param("status", "CONFIRMEE")
                        .header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));
    }
}
