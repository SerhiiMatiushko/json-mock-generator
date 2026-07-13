package com.example.jsonmock.pipeline;

import com.example.jsonmock.util.JsonSchemaExtractor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class ExtractSchemaStep {

    private final JsonSchemaExtractor schemaExtractor;

    public ExtractSchemaStep(JsonSchemaExtractor schemaExtractor) {
        this.schemaExtractor = schemaExtractor;
    }

    public JsonPipelineState execute(JsonPipelineState state) {
        state.fields(schemaExtractor.extract(state.sourceNode()));
        String rootType = state.sourceNode().isObject() ? "object"
                : state.sourceNode().isArray() ? "array" : "scalar";
        long nestedObjects = state.fields().stream().filter(field -> "object".equals(field.type())).count();
        long arrays = state.fields().stream().filter(field -> "array".equals(field.type())).count();
        state.description("The root is a JSON %s with %d documented path(s), including %d nested object(s) and %d array(s). "
                .formatted(rootType, state.fields().size(), nestedObjects, arrays)
                + "The generated mock must preserve all paths, value types, nesting, and array shapes.");
        return state;
    }
}
