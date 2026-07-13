package com.example.jsonmock.prompt;

import com.example.jsonmock.dto.FieldDescriptionDto;

import java.util.List;

public final class PromptTemplates {

    private PromptTemplates() {
    }

    public static String analysisPrompt(String sourceJson) {
        return """
                Analyze the JSON below as a data contract. Do not invent fields. Inspect every nested field and
                the structure of array elements. Detect formats such as email, phone, UUID, date, datetime, URL,
                country, city, currency, amount, status, and enum-like values. Explain business meaning in simple
                language and provide a realistic mock-generation rule for each field.

                Return JSON only. Never include Markdown or the source values outside the JSON response.

                SOURCE JSON:
                %s
                """.formatted(sourceJson);
    }

    public static String describeFieldsPrompt(List<FieldDescriptionDto> fields) {
        StringBuilder fieldList = new StringBuilder();
        for (FieldDescriptionDto field : fields) {
            fieldList.append("- path=").append(field.path())
                    .append(", type=").append(field.type())
                    .append(", format=").append(field.format())
                    .append(", example=").append(String.valueOf(field.exampleValue()))
                    .append('\n');
        }
        return """
                You are describing fields from an existing JSON contract. For every provided path, infer a concise
                business description and a concrete mock-data rule. Do not add, remove, rename, or reorder paths.
                Treat examples as potentially sensitive and never repeat them in descriptions.

                Return only a valid JSON array with this exact shape:
                [{"path":"...","description":"...","mockGenerationRule":"..."}]

                FIELDS:
                %s
                """.formatted(fieldList);
    }

    public static String generationPrompt(String sourceJson, String userPrompt) {
        return """
                Generate a new mock JSON document from the source below.

                STRICT RULES:
                - Return only valid JSON. No Markdown, comments, or explanations.
                - Preserve every field name, nesting level, array length, and array item structure.
                - Do not add or remove fields.
                - Preserve JSON value types.
                - Replace values with different but semantically similar realistic mock values.
                - IDs, dates, timestamps, emails, names, addresses, URLs, amounts, and phone numbers must keep their format.
                - Status or enum-like values must remain logically plausible and keep the casing style.
                - Booleans stay booleans, numbers stay numbers, and null stays null unless explicitly appropriate.
                - Use example.com/example.org domains and clearly fictional data where possible.

                ADDITIONAL FIELD GUIDANCE:
                %s

                SOURCE JSON:
                %s
                """.formatted(userPrompt == null ? "" : userPrompt, sourceJson);
    }

    public static String structureValidationPrompt(String sourceJson, String generatedJson) {
        return """
                Compare the structure of SOURCE and GENERATED JSON. Check identical field names, nesting, types,
                array lengths and item structures, with no missing or extra fields. Return only:
                {"matches":true,"differences":[]}
                or the same object with matches=false and short JSON-path differences.

                SOURCE:
                %s

                GENERATED:
                %s
                """.formatted(sourceJson, generatedJson);
    }
}
