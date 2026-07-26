package com.example.backend.api;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CRUD admin sur categories / biens / services municipaux, et verification de la matrice
 * de securite (anonyme / citoyen / admin) sur ces memes routes de mutation.
 */
class AdminCatalogApiTest extends BaseApiTest {

    private Long createCategorie(String nom, String type) throws Exception {
        String json = """
            {"nom":"%s","description":"Categorie de test","type":"%s","parentId":null}
            """.formatted(nom, type);
        MockMultipartFile part = new MockMultipartFile("categorie", "", "application/json", json.getBytes());

        MvcResult result = mockMvc.perform(multipart("/api/categories")
                        .file(part)
                        .header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void categorie_create_isPublicRead_thenAdminCanUpdateAndDelete() throws Exception {
        Long id = createCategorie("Cat Test " + System.nanoTime(), "biens");

        mockMvc.perform(get("/api/categories/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("biens"));

        String updateJson = """
            {"nom":"Cat Renommee","description":"Maj","type":"biens","parentId":null}
            """;
        MockMultipartFile part = new MockMultipartFile("categorie", "", "application/json", updateJson.getBytes());

        mockMvc.perform(multipart("/api/categories/" + id)
                        .file(part)
                        .with(req -> { req.setMethod("PUT"); return req; })
                        .header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Cat Renommee"));

        mockMvc.perform(delete("/api/categories/" + id).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());
    }

    @Test
    void categorie_create_withoutAuth_isRejected() throws Exception {
        String json = """
            {"nom":"Sans auth","description":"x","type":"biens","parentId":null}
            """;
        MockMultipartFile part = new MockMultipartFile("categorie", "", "application/json", json.getBytes());

        mockMvc.perform(multipart("/api/categories").file(part))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void categorie_create_withCitizenToken_isForbidden() throws Exception {
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("cat-citoyen"));
        String json = """
            {"nom":"Citoyen essaie","description":"x","type":"biens","parentId":null}
            """;
        MockMultipartFile part = new MockMultipartFile("categorie", "", "application/json", json.getBytes());

        mockMvc.perform(multipart("/api/categories").file(part).header(AUTHORIZATION, bearer(citizenToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void bien_fullCrud_asAdmin() throws Exception {
        Long categorieId = createCategorie("Cat Biens " + System.nanoTime(), "biens");

        String createBody = """
            {
              "nom": "Bien de test", "description": "desc", "localisation": "Lome",
              "prixLocation": 25000, "disponible": true, "moyensPaiement": "CASH",
              "categorieId": %d
            }
            """.formatted(categorieId);

        MvcResult createResult = mockMvc.perform(post("/api/admin/patrimoine/biens")
                        .contentType("application/json")
                        .header(AUTHORIZATION, bearer(adminToken()))
                        .content(createBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Bien de test"))
                .andReturn();

        Long bienId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/admin/patrimoine/biens/" + bienId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/patrimoine/biens/search").param("query", "test"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/admin/patrimoine/biens/" + bienId + "/disponibilite")
                        .param("disponible", "false")
                        .header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());

        String updateBody = """
            {
              "nom": "Bien modifie", "description": "desc2", "localisation": "Lome",
              "prixLocation": 30000, "disponible": false, "moyensPaiement": "CASH,CARD",
              "categorieId": %d
            }
            """.formatted(categorieId);

        mockMvc.perform(put("/api/admin/patrimoine/biens/" + bienId)
                        .contentType("application/json")
                        .header(AUTHORIZATION, bearer(adminToken()))
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Bien modifie"));

        mockMvc.perform(delete("/api/admin/patrimoine/biens/" + bienId).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isNoContent());
    }

    @Test
    void bien_mutations_withCitizenToken_areForbidden() throws Exception {
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("bien-citoyen"));
        String body = """
            {"nom":"x","description":"x","localisation":"x","prixLocation":1000,"disponible":true,"moyensPaiement":"CASH","categorieId":1}
            """;

        mockMvc.perform(post("/api/admin/patrimoine/biens")
                        .contentType("application/json")
                        .header(AUTHORIZATION, bearer(citizenToken))
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void service_fullCrud_asAdmin() throws Exception {
        Long categorieId = createCategorie("Cat Services " + System.nanoTime(), "services");

        String createBody = """
            {
              "nom": "Service de test", "description": "desc", "actif": true,
              "categorieId": %d, "piecesPath": "CNI", "prix": 1500, "moyensPaiement": "CASH"
            }
            """.formatted(categorieId);

        MvcResult createResult = mockMvc.perform(post("/api/admin/services-municipaux")
                        .contentType("application/json")
                        .header(AUTHORIZATION, bearer(adminToken()))
                        .content(createBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Service de test"))
                .andReturn();

        Long serviceId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/admin/services-municipaux/" + serviceId))
                .andExpect(status().isOk());

        String updateBody = """
            {
              "nom": "Service modifie", "description": "desc2", "actif": false,
              "categorieId": %d, "piecesPath": "CNI, Passeport", "prix": 2000, "moyensPaiement": "CASH,TMONEY"
            }
            """.formatted(categorieId);

        mockMvc.perform(put("/api/admin/services-municipaux/" + serviceId)
                        .contentType("application/json")
                        .header(AUTHORIZATION, bearer(adminToken()))
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Service modifie"));

        mockMvc.perform(delete("/api/admin/services-municipaux/" + serviceId).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());
    }
}
