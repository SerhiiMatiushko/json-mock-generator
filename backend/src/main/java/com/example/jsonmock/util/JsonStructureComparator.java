package com.example.jsonmock.util;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class JsonStructureComparator {

    public ComparisonResult compare(JsonNode source, JsonNode candidate) {
        List<String> differences = new ArrayList<>();
        compareNode(source, candidate, "$", differences);
        return new ComparisonResult(differences.isEmpty(), List.copyOf(differences));
    }

    private void compareNode(JsonNode source, JsonNode candidate, String path, List<String> differences) {
        if (!sameType(source, candidate)) {
            differences.add(path + ": expected " + typeOf(source) + ", got " + typeOf(candidate));
            return;
        }

        if (source.isObject()) {
            Set<String> sourceNames = new HashSet<>();
            source.fieldNames().forEachRemaining(sourceNames::add);
            Set<String> candidateNames = new HashSet<>();
            candidate.fieldNames().forEachRemaining(candidateNames::add);
            if (!sourceNames.equals(candidateNames)) {
                Set<String> missing = new HashSet<>(sourceNames);
                missing.removeAll(candidateNames);
                Set<String> extra = new HashSet<>(candidateNames);
                extra.removeAll(sourceNames);
                if (!missing.isEmpty()) differences.add(path + ": missing fields " + missing);
                if (!extra.isEmpty()) differences.add(path + ": extra fields " + extra);
            }
            sourceNames.stream().filter(candidate::has).forEach(name ->
                    compareNode(source.get(name), candidate.get(name), childPath(path, name), differences));
            return;
        }

        if (source.isArray()) {
            if (source.size() != candidate.size()) {
                differences.add(path + ": expected array length " + source.size() + ", got " + candidate.size());
            }
            int comparableSize = Math.min(source.size(), candidate.size());
            for (int index = 0; index < comparableSize; index++) {
                compareNode(source.get(index), candidate.get(index), path + "[" + index + "]", differences);
            }
        }
    }

    private boolean sameType(JsonNode source, JsonNode candidate) {
        if (source == null || candidate == null) return source == candidate;
        if (source.isNumber() && candidate.isNumber()) return true;
        return source.getNodeType() == candidate.getNodeType();
    }

    private String typeOf(JsonNode node) {
        return node == null ? "missing" : node.getNodeType().name().toLowerCase();
    }

    private String childPath(String parent, String child) {
        return "$".equals(parent) ? child : parent + "." + child;
    }

    public record ComparisonResult(boolean matches, List<String> differences) {
    }
}
