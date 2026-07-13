package com.example.jsonmock.pipeline;

import com.example.jsonmock.dto.FieldDescriptionDto;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@Order(40)
public class BuildGenerationPromptStep {

    public JsonPipelineState execute(JsonPipelineState state) {
        String fieldRules = state.fields().stream()
                .map(this::formatRule)
                .collect(Collectors.joining("\n"));

        state.generationPrompt("""
                Create a new JSON document using the source JSON as the exact structural contract.
                Preserve every field name, nesting level, array length, and JSON type. Do not add or remove fields.
                Replace values with different, realistic mock values that follow the inferred business semantics.
                Return valid JSON only, without Markdown or explanations.

                Field-specific rules:
                %s
                """.formatted(fieldRules));
        return state;
    }

    private String formatRule(FieldDescriptionDto field) {
        return "- %s (%s%s): %s".formatted(
                field.path(),
                field.type(),
                field.format() == null || field.format().equals(field.type()) ? "" : ", " + field.format(),
                field.mockGenerationRule());
    }
}
