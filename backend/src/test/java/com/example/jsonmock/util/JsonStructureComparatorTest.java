package com.example.jsonmock.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JsonStructureComparatorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JsonStructureComparator comparator = new JsonStructureComparator();

    @Test
    void acceptsDifferentValuesWithIdenticalStructure() throws Exception {
        var source = objectMapper.readTree("{\"id\":1,\"tags\":[\"a\"],\"active\":true}");
        var candidate = objectMapper.readTree("{\"id\":9,\"tags\":[\"b\"],\"active\":false}");

        assertThat(comparator.compare(source, candidate).matches()).isTrue();
    }

    @Test
    void reportsMissingExtraAndWrongTypeFields() throws Exception {
        var source = objectMapper.readTree("{\"id\":1,\"name\":\"A\"}");
        var candidate = objectMapper.readTree("{\"id\":\"1\",\"extra\":true}");

        var result = comparator.compare(source, candidate);

        assertThat(result.matches()).isFalse();
        assertThat(result.differences()).anyMatch(value -> value.contains("missing fields"));
        assertThat(result.differences()).anyMatch(value -> value.contains("extra fields"));
        assertThat(result.differences()).anyMatch(value -> value.contains("expected number"));
    }
}
