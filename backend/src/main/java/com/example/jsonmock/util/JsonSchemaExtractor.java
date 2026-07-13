package com.example.jsonmock.util;

import com.example.jsonmock.dto.FieldDescriptionDto;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class JsonSchemaExtractor {

    private static final Pattern UUID = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern DATE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern DATETIME = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T.*");
    private static final Pattern URL = Pattern.compile("^https?://.+", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9() .-]{7,}$");

    public List<FieldDescriptionDto> extract(JsonNode root) {
        List<FieldDescriptionDto> fields = new ArrayList<>();
        if (root.isObject()) {
            walkObject(root, "", fields);
        } else if (root.isArray()) {
            fields.add(describe("$", root, "array"));
            walkArray(root, "$", fields);
        } else {
            fields.add(describe("$", root, inferFormat("$", root)));
        }
        return List.copyOf(fields);
    }

    private void walkObject(JsonNode object, String parentPath, List<FieldDescriptionDto> fields) {
        Iterator<Map.Entry<String, JsonNode>> iterator = object.fields();
        while (iterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = iterator.next();
            String path = parentPath.isBlank() ? entry.getKey() : parentPath + "." + entry.getKey();
            JsonNode value = entry.getValue();
            fields.add(describe(path, value, inferFormat(entry.getKey(), value)));
            if (value.isObject()) {
                walkObject(value, path, fields);
            } else if (value.isArray()) {
                walkArray(value, path, fields);
            }
        }
    }

    private void walkArray(JsonNode array, String path, List<FieldDescriptionDto> fields) {
        if (array.isEmpty()) return;
        JsonNode representative = array.get(0);
        String elementPath = path + "[]";
        if (representative.isObject()) {
            walkObject(representative, elementPath, fields);
        } else if (representative.isArray()) {
            fields.add(describe(elementPath, representative, "array"));
            walkArray(representative, elementPath, fields);
        } else {
            fields.add(describe(elementPath, representative, inferFormat(lastSegment(path), representative)));
        }
    }

    private FieldDescriptionDto describe(String path, JsonNode node, String format) {
        String fieldName = lastSegment(path);
        String type = typeOf(node);
        Object example = exampleOf(node);
        return new FieldDescriptionDto(
                path,
                type,
                format,
                example,
                descriptionFor(fieldName, type, format),
                generationRuleFor(fieldName, type, format)
        );
    }

    private Object exampleOf(JsonNode node) {
        if (node.isObject()) return "Object with %d field(s)".formatted(node.size());
        if (node.isArray()) return "Array with %d item(s)".formatted(node.size());
        if (node.isNull()) return null;
        if (node.isBoolean()) return node.booleanValue();
        if (node.isIntegralNumber()) return node.longValue();
        if (node.isFloatingPointNumber()) return node.doubleValue();
        return node.asText();
    }

    private String typeOf(JsonNode node) {
        if (node.isObject()) return "object";
        if (node.isArray()) return "array";
        if (node.isTextual()) return "string";
        if (node.isNumber()) return "number";
        if (node.isBoolean()) return "boolean";
        if (node.isNull()) return "null";
        return "unknown";
    }

    private String inferFormat(String fieldName, JsonNode node) {
        if (node.isObject()) return "object";
        if (node.isArray()) return "array";
        if (!node.isTextual()) return node.isNumber() ? numericFormat(fieldName) : typeOf(node);

        String value = node.asText();
        String name = fieldName.toLowerCase(Locale.ROOT);
        if (UUID.matcher(value).matches()) return "uuid";
        if (EMAIL.matcher(value).matches()) return "email";
        if (DATETIME.matcher(value).matches()) return "datetime";
        if (DATE.matcher(value).matches()) return "date";
        if (URL.matcher(value).matches()) return "url";
        if (PHONE.matcher(value).matches() || name.contains("phone") || name.contains("mobile")) return "phone";
        if (name.equals("id") || name.endsWith("id") || name.endsWith("_id")) return "id";
        if (name.contains("firstname") || name.equals("first_name") || name.equals("name")) return "name";
        if (name.contains("lastname") || name.equals("last_name") || name.equals("surname")) return "name";
        if (name.contains("address") || name.contains("street")) return "address";
        if (name.contains("city")) return "city";
        if (name.contains("country")) return "country";
        if (name.contains("currency")) return "currency";
        if (name.contains("status") || name.contains("state") || name.contains("type")) return "enum-like";
        return "text";
    }

    private String numericFormat(String fieldName) {
        String name = fieldName.toLowerCase(Locale.ROOT);
        if (name.contains("amount") || name.contains("price") || name.contains("total") || name.contains("cost")) return "amount";
        if (name.contains("count") || name.contains("quantity") || name.equals("qty")) return "quantity";
        return "number";
    }

    private String descriptionFor(String fieldName, String type, String format) {
        String readable = humanize(fieldName);
        return switch (format) {
            case "uuid", "id" -> "Unique identifier for " + readable + ".";
            case "email" -> "Email address associated with " + readable + ".";
            case "phone" -> "Contact phone number for " + readable + ".";
            case "date" -> "Calendar date represented by " + readable + ".";
            case "datetime" -> "Date and time when " + readable + " occurred.";
            case "url" -> "Web address associated with " + readable + ".";
            case "amount" -> "Business amount represented by " + readable + ".";
            case "currency" -> "Currency code used for monetary values.";
            case "status", "enum-like" -> "Controlled business state or category for " + readable + ".";
            case "object" -> "Nested object containing details about " + readable + ".";
            case "array" -> "Collection of values associated with " + readable + ".";
            default -> "The %s value for %s.".formatted(type, readable);
        };
    }

    private String generationRuleFor(String fieldName, String type, String format) {
        return switch (format) {
            case "uuid" -> "Generate a new RFC 4122 UUID.";
            case "id" -> "Generate a different identifier while preserving the current format and length.";
            case "email" -> "Generate a different realistic, non-deliverable example email.";
            case "phone" -> "Generate a different realistic phone number in the same visual format.";
            case "date" -> "Generate a different realistic date using the same date format.";
            case "datetime" -> "Generate a different realistic timestamp using the same timezone and precision style.";
            case "url" -> "Generate a safe example URL with the same URL shape.";
            case "name" -> "Generate a different realistic person name in the same locale and style.";
            case "address", "city", "country" -> "Generate a different realistic " + format + " in the same locale/style.";
            case "currency" -> "Use a valid ISO 4217 currency code appropriate to the surrounding data.";
            case "amount" -> "Generate a different plausible amount with the same numeric type and precision.";
            case "quantity" -> "Generate a different non-negative quantity with the same numeric type.";
            case "enum-like" -> "Use another logically valid business value with the same casing convention.";
            case "object" -> "Keep the object and all of its existing fields unchanged in structure.";
            case "array" -> "Keep the array length and element structure; replace values inside each item.";
            case "boolean" -> "Keep the value boolean and choose a contextually plausible value.";
            case "null" -> "Keep null unless the generation prompt explicitly makes a replacement appropriate.";
            default -> "Generate a different plausible %s for %s while preserving its type.".formatted(type, humanize(fieldName));
        };
    }

    private String lastSegment(String path) {
        String value = path.replace("[]", "");
        int dot = value.lastIndexOf('.');
        return dot >= 0 ? value.substring(dot + 1) : value;
    }

    private String humanize(String fieldName) {
        String spaced = fieldName.replaceAll("([a-z0-9])([A-Z])", "$1 $2")
                .replace('_', ' ')
                .replace('-', ' ')
                .trim();
        return spaced.isBlank() ? "this field" : spaced.toLowerCase(Locale.ROOT);
    }
}
