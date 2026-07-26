package com.example.backend.api;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Parcours citoyen de bout en bout : dossiers (multipart), reservations, rendez-vous.
 */
class CitizenWorkflowApiTest extends BaseApiTest {

    private Long createBienAsAdmin() throws Exception {
        String categorieJson = """
            {"nom":"Cat RDV %d","description":"x","type":"biens","parentId":null}
            """.formatted(System.nanoTime());
        MockMultipartFile part = new MockMultipartFile("categorie", "", "application/json", categorieJson.getBytes());
        MvcResult catResult = mockMvc.perform(multipart("/api/categories").file(part).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk())
                .andReturn();
        Long categorieId = objectMapper.readTree(catResult.getResponse().getContentAsString()).get("id").asLong();

        String bienJson = """
            {"nom":"Salle test","description":"x","localisation":"Lome","prixLocation":10000,"disponible":true,"moyensPaiement":"CASH","categorieId":%d}
            """.formatted(categorieId);
        MvcResult bienResult = mockMvc.perform(post("/api/admin/patrimoine/biens")
                        .contentType("application/json").header(AUTHORIZATION, bearer(adminToken())).content(bienJson))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(bienResult.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void dossier_createAndListAndGet_asCitoyen() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("dossier"));

        String requestJson = """
            {"typePrestation":"ACTE_NAISSANCE","description":"Demande de test","details":{"nomEnfant":"Test Enfant"}}
            """;
        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", requestJson.getBytes());

        MvcResult createResult = mockMvc.perform(multipart("/api/citoyen/dossiers")
                        .file(requestPart)
                        .header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.typePrestation").value("ACTE_NAISSANCE"))
                .andReturn();

        Long dossierId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/citoyen/dossiers").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/citoyen/dossiers/" + dossierId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dossierId));
    }

    @Test
    void dossiers_areIsolatedPerCitoyen() throws Exception {
        String tokenA = registerAndLogin("ROLE_CITOYEN", uniqueEmail("dossierA"));
        String tokenB = registerAndLogin("ROLE_CITOYEN", uniqueEmail("dossierB"));

        String requestJson = """
            {"typePrestation":"CERTIFICAT","description":"Dossier de A","details":{}}
            """;
        MockMultipartFile requestPart = new MockMultipartFile("request", "", "application/json", requestJson.getBytes());
        mockMvc.perform(multipart("/api/citoyen/dossiers").file(requestPart).header(AUTHORIZATION, bearer(tokenA)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/citoyen/dossiers").header(AUTHORIZATION, bearer(tokenB)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void reservation_createListCancel_asCitoyen() throws Exception {
        Long bienId = createBienAsAdmin();
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("resa"));

        String createBody = """
            {"bienId": %d, "dateDebut": "2027-01-15T10:00:00", "dateFin": "2027-01-15T14:00:00", "motif": "Mariage"}
            """.formatted(bienId);

        MvcResult createResult = mockMvc.perform(post("/api/citoyen/reservations")
                        .contentType("application/json").header(AUTHORIZATION, bearer(token)).content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.motif").value("Mariage"))
                .andReturn();

        Long reservationId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/citoyen/reservations/mes-reservations").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/citoyen/reservations/" + reservationId).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/citoyen/reservations/" + reservationId + "/annuler").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
    }

    @Test
    void reservation_withoutAuth_isRejected() throws Exception {
        String createBody = """
            {"bienId": 1, "dateDebut": "2027-01-15T10:00:00", "dateFin": "2027-01-15T14:00:00", "motif": "Test"}
            """;
        mockMvc.perform(post("/api/citoyen/reservations").contentType("application/json").content(createBody))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void rdv_createAndListMine() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("rdv"));

        String createBody = """
            {"motif": "Depot de dossier", "dateDebut": "2027-02-01T09:00:00", "dateFin": "2027-02-01T09:30:00"}
            """;

        mockMvc.perform(post("/api/rdvs").contentType("application/json").header(AUTHORIZATION, bearer(token)).content(createBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motif").value("Depot de dossier"));

        mockMvc.perform(get("/api/rdvs/mes-rdvs").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void rdv_missingMotif_isRejected() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("rdv-bad"));
        String createBody = """
            {"motif": "", "dateDebut": "2027-02-01T09:00:00"}
            """;

        mockMvc.perform(post("/api/rdvs").contentType("application/json").header(AUTHORIZATION, bearer(token)).content(createBody))
                .andExpect(status().isBadRequest());
    }
}
