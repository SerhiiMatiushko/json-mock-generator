package com.example.jsonmock.pipeline;

import com.example.jsonmock.util.JsonUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class ValidateJsonStep {

    private final JsonUtils jsonUtils;

    public ValidateJsonStep(JsonUtils jsonUtils) {
        this.jsonUtils = jsonUtils;
    }

    public JsonPipelineState execute(JsonPipelineState state) {
        state.sourceNode(jsonUtils.parse(state.sourceJson()));
        return state;
    }
}
