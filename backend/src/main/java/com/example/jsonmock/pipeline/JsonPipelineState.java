package com.example.jsonmock.pipeline;

import com.example.jsonmock.dto.FieldDescriptionDto;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

public class JsonPipelineState {

    private final String sourceJson;
    private JsonNode sourceNode;
    private List<FieldDescriptionDto> fields = List.of();
    private String description;
    private String generationPrompt;
    private String generatedJson;

    public JsonPipelineState(String sourceJson) {
        this.sourceJson = sourceJson;
    }

    public String sourceJson() { return sourceJson; }
    public JsonNode sourceNode() { return sourceNode; }
    public void sourceNode(JsonNode value) { sourceNode = value; }
    public List<FieldDescriptionDto> fields() { return fields; }
    public void fields(List<FieldDescriptionDto> value) { fields = List.copyOf(value); }
    public String description() { return description; }
    public void description(String value) { description = value; }
    public String generationPrompt() { return generationPrompt; }
    public void generationPrompt(String value) { generationPrompt = value; }
    public String generatedJson() { return generatedJson; }
    public void generatedJson(String value) { generatedJson = value; }
}
