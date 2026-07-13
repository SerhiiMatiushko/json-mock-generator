package com.example.jsonmock.pipeline;

import com.example.jsonmock.exception.GeneratedJsonMismatchException;
import com.example.jsonmock.exception.InvalidJsonException;
import com.example.jsonmock.service.LocalMockDataGenerator;
import com.example.jsonmock.util.JsonStructureComparator;
import com.example.jsonmock.util.JsonUtils;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(60)
public class ValidateGeneratedJsonStep {

    private static final Logger log = LoggerFactory.getLogger(ValidateGeneratedJsonStep.class);

    private final JsonUtils jsonUtils;
    private final JsonStructureComparator structureComparator;
    private final LocalMockDataGenerator localMockDataGenerator;

    public ValidateGeneratedJsonStep(JsonUtils jsonUtils,
                                     JsonStructureComparator structureComparator,
                                     LocalMockDataGenerator localMockDataGenerator) {
        this.jsonUtils = jsonUtils;
        this.structureComparator = structureComparator;
        this.localMockDataGenerator = localMockDataGenerator;
    }

    public JsonPipelineState execute(JsonPipelineState state) {
        JsonNode generated = parseOrFallback(state);
        JsonStructureComparator.ComparisonResult comparison =
                structureComparator.compare(state.sourceNode(), generated);

        if (!comparison.matches()) {
            log.warn("Generated JSON structure mismatch; retrying with local generator differences={}",
                    comparison.differences().size());
            generated = localMockDataGenerator.generate(state.sourceNode());
            comparison = structureComparator.compare(state.sourceNode(), generated);
        }
        if (!comparison.matches()) {
            throw new GeneratedJsonMismatchException(
                    "Generated JSON does not match the source structure: " + String.join("; ", comparison.differences()));
        }
        state.generatedJson(jsonUtils.prettyPrint(generated));
        return state;
    }

    private JsonNode parseOrFallback(JsonPipelineState state) {
        try {
            return jsonUtils.parse(state.generatedJson());
        } catch (InvalidJsonException exception) {
            log.warn("Generated JSON was invalid; retrying with local generator");
            return localMockDataGenerator.generate(state.sourceNode());
        }
    }
}
