package com.example.backend.api;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthApiTest extends BaseApiTest {

    @Test
    void register_thenLogin_citoyen_succeeds() throws Exception {
        String email = uniqueEmail("citoyen");
        String registerBody = """
            {
              "nom": "Ama", "prenom": "Koffi", "email": "%s",
              "password": "password123", "telephone": "90112233", "role": "ROLE_CITOYEN"
            }
            """.formatted(email);

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(registerBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("ROLE_CITOYEN"));

        String loginBody = """
            { "email": "%s", "password": "password123" }
            """.formatted(email);

        mockMvc.perform(post("/api/auth/login").contentType("application/json").content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(email));
    }

    @Test
    void register_asAdmin_isRejected() throws Exception {
        String body = """
            {
              "nom": "Hack", "prenom": "Er", "email": "%s",
              "password": "password123", "telephone": "90000001", "role": "ROLE_ADMIN"
            }
            """.formatted(uniqueEmail("hacker"));

        // AuthServiceImpl.register refuse explicitement l'auto-inscription en ADMIN/SUPER_ADMIN.
        // La BadRequestException levee n'est pas mappee dans GlobalExceptionHandler et remonte
        // donc comme 500 (comportement actuel constate, pas un 400 comme le nom le suggererait).
        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void register_withInvalidRole_isRejected() throws Exception {
        String body = """
            {
              "nom": "X", "prenom": "Y", "email": "%s",
              "password": "password123", "telephone": "90000002", "role": "NOT_A_ROLE"
            }
            """.formatted(uniqueEmail("badrole"));

        mockMvc.perform(post("/api/auth/register").contentType("application/json").content(body))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void login_withWrongPassword_isRejected() throws Exception {
        String email = uniqueEmail("wrongpass");
        registerAndLogin("ROLE_CITOYEN", email);

        String body = """
            { "email": "%s", "password": "not-the-password" }
            """.formatted(email);

        // AuthenticationManager.authenticate() leve BadCredentialsException, non mappee
        // specifiquement dans GlobalExceptionHandler -> remonte comme 500 (constate),
        // pas comme un 401 propre. A corriger un jour cote backend, teste ici tel quel.
        mockMvc.perform(post("/api/auth/login").contentType("application/json").content(body))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void login_admin_seededAccount_succeeds() throws Exception {
        String body = """
            { "email": "admin@lome.tg", "password": "admin123" }
            """;

        mockMvc.perform(post("/api/auth/login").contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ROLE_ADMIN"));
    }
}
