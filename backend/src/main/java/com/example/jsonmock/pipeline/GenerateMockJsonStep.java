package com.example.jsonmock.pipeline;

import com.example.jsonmock.service.AiJsonService;
import com.example.jsonmock.service.LocalMockDataGenerator;
import com.example.jsonmock.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(50)
public class GenerateMockJsonStep {

    private static final Logger log = LoggerFactory.getLogger(GenerateMockJsonStep.class);

    private final AiJsonService aiJsonService;
    private final LocalMockDataGenerator localMockDataGenerator;
    private final JsonUtils jsonUtils;

    public GenerateMockJsonStep(AiJsonService aiJsonService,
                                LocalMockDataGenerator localMockDataGenerator,
                                JsonUtils jsonUtils) {
        this.aiJsonService = aiJsonService;
        this.localMockDataGenerator = localMockDataGenerator;
        this.jsonUtils = jsonUtils;
    }

    public JsonPipelineState execute(JsonPipelineState state) {
        String aiResult = aiJsonService.generateMockJson(state.sourceJson(), state.generationPrompt());
        if (aiResult != null && !aiResult.isBlank()) {
            log.info("Using AI-generated mock JSON candidate");
            state.generatedJson(aiResult);
        } else {
            log.info("Using local mock JSON generator");
            state.generatedJson(jsonUtils.prettyPrint(localMockDataGenerator.generate(state.sourceNode())));
        }
        return state;
    }
}
