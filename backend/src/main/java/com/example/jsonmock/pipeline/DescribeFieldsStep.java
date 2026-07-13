package com.example.jsonmock.pipeline;

import com.example.jsonmock.service.AiJsonService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(30)
public class DescribeFieldsStep {

    private final AiJsonService aiJsonService;

    public DescribeFieldsStep(AiJsonService aiJsonService) {
        this.aiJsonService = aiJsonService;
    }

    public JsonPipelineState execute(JsonPipelineState state) {
        state.fields(aiJsonService.enrichFieldDescriptions(state.fields()));
        return state;
    }
}
