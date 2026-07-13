package com.example.jsonmock.controller;

import com.example.jsonmock.dto.AnalyzeJsonRequest;
import com.example.jsonmock.dto.AnalyzeJsonResponse;
import com.example.jsonmock.dto.GenerateMockJsonRequest;
import com.example.jsonmock.dto.GenerateMockJsonResponse;
import com.example.jsonmock.service.JsonAnalysisService;
import com.example.jsonmock.service.MockJsonGenerationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/json")
public class JsonAnalysisController {

    private static final Logger LOGGER = LoggerFactory.getLogger(JsonAnalysisController.class);

    private final JsonAnalysisService jsonAnalysisService;
    private final MockJsonGenerationService mockJsonGenerationService;

    public JsonAnalysisController(JsonAnalysisService jsonAnalysisService,
                                  MockJsonGenerationService mockJsonGenerationService) {
        this.jsonAnalysisService = jsonAnalysisService;
        this.mockJsonGenerationService = mockJsonGenerationService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AnalyzeJsonResponse> analyze(@Valid @RequestBody AnalyzeJsonRequest request) {
        LOGGER.info("POST /analyze");
        return ResponseEntity.ok(jsonAnalysisService.analyze(request.jsonInput()));
    }

    @PostMapping("/generate-mock")
    public ResponseEntity<GenerateMockJsonResponse> generateMock(
            @Valid @RequestBody GenerateMockJsonRequest request) {
        LOGGER.info("POST /generate-mock");
        return ResponseEntity.ok(mockJsonGenerationService.generate(
                request.sourceJson(), request.generationPrompt()));
    }
}
