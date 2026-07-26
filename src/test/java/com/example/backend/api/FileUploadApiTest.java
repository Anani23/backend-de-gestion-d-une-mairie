package com.example.backend.api;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FileUploadApiTest extends BaseApiTest {

    @Test
    void uploadPdf_thenDisplay_roundTrip() throws Exception {
        String token = registerAndLogin("ROLE_CITOYEN", uniqueEmail("upload"));
        MockMultipartFile file = new MockMultipartFile(
                "file", "piece.pdf", "application/pdf", "contenu de test".getBytes());

        var result = mockMvc.perform(multipart("/api/files/upload-pdf").file(file).header(AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andReturn();

        String path = result.getResponse().getContentAsString();
        // Le controleur renvoie un chemin du type /api/files/display/{uuid}_piece.pdf
        String fileName = path.substring(path.lastIndexOf('/') + 1);

        mockMvc.perform(get("/api/files/display/" + fileName))
                .andExpect(status().isOk());
    }

    @Test
    void uploadPdf_withoutAuth_isRejected() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "piece.pdf", "application/pdf", "x".getBytes());
        mockMvc.perform(multipart("/api/files/upload-pdf").file(file))
                .andExpect(status().is4xxClientError());
    }
}
