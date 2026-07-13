package com.example.jsonmock.service;

import com.example.jsonmock.dto.GenerateMockJsonResponse;
import com.example.jsonmock.pipeline.GenerateMockJsonStep;
import com.example.jsonmock.pipeline.JsonPipelineState;
import com.example.jsonmock.pipeline.ValidateGeneratedJsonStep;
import com.example.jsonmock.pipeline.ValidateJsonStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class MockJsonGenerationService {

    private static final Logger log = LoggerFactory.getLogger(MockJsonGenerationService.class);

    private final ValidateJsonStep validateJsonStep;
    private final GenerateMockJsonStep generateMockJsonStep;
    private final ValidateGeneratedJsonStep validateGeneratedJsonStep;

    public MockJsonGenerationService(ValidateJsonStep validateJsonStep,
                                     GenerateMockJsonStep generateMockJsonStep,
                                     ValidateGeneratedJsonStep validateGeneratedJsonStep) {
        this.validateJsonStep = validateJsonStep;
        this.generateMockJsonStep = generateMockJsonStep;
        this.validateGeneratedJsonStep = validateGeneratedJsonStep;
    }

    public GenerateMockJsonResponse generate(String sourceJson, String generationPrompt) {
        long startedAt = System.nanoTime();
        log.info("Mock JSON generation started sourceCharacters={} promptCharacters={}",
                lengthOf(sourceJson), lengthOf(generationPrompt));

        JsonPipelineState state = new JsonPipelineState(sourceJson);
        state.generationPrompt(generationPrompt == null ? "" : generationPrompt);
        validateJsonStep.execute(state);
        generateMockJsonStep.execute(state);
        validateGeneratedJsonStep.execute(state);

        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
        log.info("Mock JSON generation completed resultCharacters={} durationMs={}",
                lengthOf(state.generatedJson()), durationMs);
        return new GenerateMockJsonResponse(true, state.generatedJson());
    }

    private int lengthOf(String value) {
        return value == null ? 0 : value.length();
    }
}
