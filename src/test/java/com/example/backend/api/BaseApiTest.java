package com.example.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base commune pour les tests d'integration API : demarre le contexte Spring complet
 * (base H2 en memoire, cf. src/test/resources/application.properties) et fournit des
 * raccourcis pour s'inscrire/s'authentifier sous les differents roles de l'application.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
public abstract class BaseApiTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    private String adminTokenCache;

    @BeforeEach
    void resetAdminTokenCacheIfNeeded() {
        // rien a faire : le compte admin est reseme au demarrage du contexte (AdminInitializer)
    }

    protected String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8) + "@test.tg";
    }

    /** Inscrit un nouvel utilisateur avec le role donne ("ROLE_CITOYEN" ou "ROLE_AGENT") et renvoie son JWT. */
    protected String registerAndLogin(String role, String email) throws Exception {
        String body = """
            {
              "nom": "Test",
              "prenom": "User",
              "email": "%s",
              "password": "password123",
              "telephone": "90000000",
              "role": "%s"
            }
            """.formatted(email, role);

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk());

        return login(email, "password123");
    }

    protected String login(String email, String password) throws Exception {
        String body = """
            { "email": "%s", "password": "%s" }
            """.formatted(email, password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    /** Token admin : reutilise le compte super-admin seme par AdminInitializer au demarrage. */
    protected String adminToken() throws Exception {
        if (adminTokenCache == null) {
            adminTokenCache = login("admin@lome.tg", "admin123");
        }
        return adminTokenCache;
    }

    protected String bearer(String token) {
        return "Bearer " + token;
    }
}
