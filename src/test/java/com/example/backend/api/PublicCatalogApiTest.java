package com.example.backend.api;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Endpoints publics (aucun JWT requis) : doivent tous repondre 200 meme sans authentification.
 */
class PublicCatalogApiTest extends BaseApiTest {

    @Test
    void categoriesTree_isPublic() throws Exception {
        mockMvc.perform(get("/api/categories/tree"))
                .andExpect(status().isOk());
    }

    @Test
    void categoriesTree_filteredByType_isPublic() throws Exception {
        mockMvc.perform(get("/api/categories/tree").param("type", "biens"))
                .andExpect(status().isOk());
    }

    @Test
    void publicBiens_isPublic() throws Exception {
        mockMvc.perform(get("/api/publics/biens"))
                .andExpect(status().isOk());
    }

    @Test
    void publicServicesCatalogue_isPublic() throws Exception {
        mockMvc.perform(get("/api/publics/prestations/catalogue"))
                .andExpect(status().isOk());
    }

    @Test
    void publicIndicateurs_isPublic() throws Exception {
        mockMvc.perform(get("/api/publics/prestations/indicateurs"))
                .andExpect(status().isOk());
    }

    @Test
    void adminBiensGet_isPublicDespitePrefix() throws Exception {
        // GET /api/admin/patrimoine/biens est explicitement autorise sans JWT dans SecurityConfig,
        // contrairement au reste de /api/admin/** : on verifie que ce comportement voulu tient.
        mockMvc.perform(get("/api/admin/patrimoine/biens"))
                .andExpect(status().isOk());
    }

    @Test
    void adminServicesGet_isPublicDespitePrefix() throws Exception {
        mockMvc.perform(get("/api/admin/services-municipaux"))
                .andExpect(status().isOk());
    }

    @Test
    void actualitesGet_isPublic() throws Exception {
        // La page Actualites du frontend est routee comme publique : la lecture doit
        // fonctionner sans JWT (regression corrigee dans SecurityConfig).
        mockMvc.perform(get("/api/actualites"))
                .andExpect(status().isOk());
    }
}
