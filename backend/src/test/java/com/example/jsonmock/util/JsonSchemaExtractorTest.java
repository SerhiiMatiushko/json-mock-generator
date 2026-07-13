package com.example.jsonmock.util;

import com.example.jsonmock.dto.FieldDescriptionDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonSchemaExtractorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JsonSchemaExtractor extractor = new JsonSchemaExtractor();

    @Test
    void extractsNestedObjectsAndArrayItemPaths() throws Exception {
        var source = objectMapper.readTree("""
                {"customer":{"email":"person@example.com"},"items":[{"id":7,"active":true}]}
                """);

        List<FieldDescriptionDto> fields = extractor.extract(source);

        assertThat(fields).extracting(FieldDescriptionDto::path)
                .containsExactly("customer", "customer.email", "items", "items[].id", "items[].active");
        assertThat(fields).filteredOn(field -> field.path().equals("customer.email"))
                .singleElement().extracting(FieldDescriptionDto::format).isEqualTo("email");
    }
}
