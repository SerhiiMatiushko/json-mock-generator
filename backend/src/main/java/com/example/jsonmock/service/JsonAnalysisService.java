package com.example.jsonmock.service;

import com.example.jsonmock.dto.AnalyzeJsonResponse;
import com.example.jsonmock.pipeline.BuildGenerationPromptStep;
import com.example.jsonmock.pipeline.DescribeFieldsStep;
import com.example.jsonmock.pipeline.ExtractSchemaStep;
import com.example.jsonmock.pipeline.JsonPipelineState;
import com.example.jsonmock.pipeline.ValidateJsonStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class JsonAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(JsonAnalysisService.class);

    private final ValidateJsonStep validateJsonStep;
    private final ExtractSchemaStep extractSchemaStep;
    private final DescribeFieldsStep describeFieldsStep;
    private final BuildGenerationPromptStep buildGenerationPromptStep;

    public JsonAnalysisService(ValidateJsonStep validateJsonStep,
                               ExtractSchemaStep extractSchemaStep,
                               DescribeFieldsStep describeFieldsStep,
                               BuildGenerationPromptStep buildGenerationPromptStep) {
        this.validateJsonStep = validateJsonStep;
        this.extractSchemaStep = extractSchemaStep;
        this.describeFieldsStep = describeFieldsStep;
        this.buildGenerationPromptStep = buildGenerationPromptStep;
    }

    public AnalyzeJsonResponse analyze(String jsonInput) {
        long startedAt = System.nanoTime();
        log.info("JSON analysis started sourceCharacters={}", lengthOf(jsonInput));

        JsonPipelineState state = new JsonPipelineState(jsonInput);
        validateJsonStep.execute(state);
        extractSchemaStep.execute(state);
        describeFieldsStep.execute(state);
        buildGenerationPromptStep.execute(state);

        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
        log.info("JSON analysis completed fields={} promptCharacters={} durationMs={}",
                state.fields().size(), lengthOf(state.generationPrompt()), durationMs);
        return new AnalyzeJsonResponse(true, state.description(), state.generationPrompt(), state.fields());
    }

    private int lengthOf(String value) {
        return value == null ? 0 : value.length();
    }
}
