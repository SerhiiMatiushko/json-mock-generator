package com.example.jsonmock.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.ai.model.chat=none")
@AutoConfigureMockMvc
class JsonAnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void analyzesValidJson() throws Exception {
        mockMvc.perform(post("/api/json/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jsonInput":"{\\\"customer\\\":{\\\"email\\\":\\\"person@example.com\\\"}}"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-ID"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.fields[1].path").value("customer.email"))
                .andExpect(jsonPath("$.fields[1].format").value("email"));
    }

    @Test
    void preservesSafeRequestIdForLogCorrelation() throws Exception {
        mockMvc.perform(post("/api/json/analyze")
                        .header("X-Request-ID", "frontend-42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonInput\":\"{\\\"id\\\":1}\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Request-ID", "frontend-42"));
    }

    @Test
    void returnsReadableErrorForInvalidJson() throws Exception {
        mockMvc.perform(post("/api/json/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jsonInput\":\"{broken}\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("INVALID_JSON"));
    }

    @Test
    void generatesStructurallyCompatibleMock() throws Exception {
        mockMvc.perform(post("/api/json/generate-mock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sourceJson":"{\\\"id\\\":7,\\\"active\\\":true}","generationPrompt":"Keep structure"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.mockJson").isString());
    }
}
