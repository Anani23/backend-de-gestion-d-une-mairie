package com.example.backend.api;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Notifications, actualites, gestion admin des utilisateurs, tableau de bord statistiques.
 */
class MiscApiTest extends BaseApiTest {

    @Test
    void notifications_forNewCitoyen_areEmpty() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("notif"));

        mockMvc.perform(get("/api/notifications").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/notifications/unread/count").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(0));
    }

    @Test
    void notifications_withoutAuth_isRejected() throws Exception {
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void actualite_createListGetDelete_asAuthenticatedUser() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("actu"));

        String body = """
            {"titre": "Inauguration", "contenu": "Contenu de test", "image": null}
            """;

        MvcResult createResult = mockMvc.perform(post("/api/actualites")
                        .contentType("application/json").header(AUTHORIZATION, bearer(token)).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Inauguration"))
                .andReturn();

        Long id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        // GET n'est pas dans la liste des routes publiques de SecurityConfig pour /api/actualites
        // (contrairement a ce qu'on pourrait attendre d'un flux d'actualites) : un JWT est requis.
        mockMvc.perform(get("/api/actualites/" + id).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/actualites").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/actualites/" + id).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminUsers_listAndCreateAndUpdateRoleAndDelete() throws Exception {
        mockMvc.perform(get("/api/admin/users").header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/users/stats/count").header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());

        String email = uniqueEmail("agent");
        String createBody = """
            {"nom":"Nouvel","prenom":"Agent","email":"%s","password":"password123","telephone":"90000009","role":"ROLE_AGENT"}
            """.formatted(email);

        MvcResult createResult = mockMvc.perform(post("/api/admin/users/create")
                        .contentType("application/json").header(AUTHORIZATION, bearer(adminToken())).content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_AGENT"))
                .andReturn();

        Long userId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/admin/users/search").param("query", email).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/admin/users/" + userId + "/roles")
                        .param("role", "ROLE_CITOYEN")
                        .header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_CITOYEN"));

        mockMvc.perform(delete("/api/admin/users/" + userId).header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminUsers_withCitizenToken_isForbidden() throws Exception {
        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("notadmin2"));
        mockMvc.perform(get("/api/admin/users").header(AUTHORIZATION, bearer(citizenToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminStats_dashboard_requiresAdminRole() throws Exception {
        mockMvc.perform(get("/api/admin/stats/dashboard").header(AUTHORIZATION, bearer(adminToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messageBienvenue").exists());

        String citizenToken = registerAndLogin("ROLE_CITOYEN", uniqueEmail("notadmin3"));
        mockMvc.perform(get("/api/admin/stats/dashboard").header(AUTHORIZATION, bearer(citizenToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void monProfil_meAndStats_asCitoyen() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("profil"));

        mockMvc.perform(get("/api/citoyen/profil/me").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_CITOYEN"));

        mockMvc.perform(get("/api/citoyen/profil/stats").header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk());
    }

    @Test
    void monProfil_withAgentToken_isForbidden() throws Exception {
        String agentToken = registerAndLogin("ROLE_AGENT", uniqueEmail("agent-profil"));
        mockMvc.perform(get("/api/citoyen/profil/me").header(AUTHORIZATION, bearer(agentToken)))
                .andExpect(status().isForbidden());
    }
}
