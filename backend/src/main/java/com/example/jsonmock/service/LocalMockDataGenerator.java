package com.example.jsonmock.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.DecimalNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.LongNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LocalMockDataGenerator {

    private static final Pattern UUID_PATTERN = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F-]{27}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^([^@]+)@([^@]+)$");
    private static final Pattern DIGITS = Pattern.compile("\\d");
    private static final List<String> FIRST_NAMES = List.of("Marta", "Noah", "Sofia", "Liam", "Olena", "Mateo");
    private static final List<String> LAST_NAMES = List.of("Koval", "Miller", "Rossi", "Wilson", "Bondar", "Garcia");
    private static final List<String> CITIES = List.of("Lviv", "Porto", "Brno", "Valencia", "Tallinn", "Graz");
    private static final List<String> COUNTRIES = List.of("Ukraine", "Portugal", "Czechia", "Spain", "Estonia", "Austria");
    private static final List<String> STATUSES = List.of("pending", "active", "approved", "processing", "completed");
    private static final List<String> CURRENCIES = List.of("EUR", "USD", "GBP", "PLN", "UAH");

    public JsonNode generate(JsonNode source) {
        return transform(source, "$", "root");
    }

    private JsonNode transform(JsonNode node, String path, String fieldName) {
        if (node.isObject()) {
            ObjectNode result = ((ObjectNode) node).objectNode();
            node.fields().forEachRemaining(entry -> result.set(
                    entry.getKey(), transform(entry.getValue(), child(path, entry.getKey()), entry.getKey())));
            return result;
        }
        if (node.isArray()) {
            ArrayNode result = ((ArrayNode) node).arrayNode();
            for (int index = 0; index < node.size(); index++) {
                result.add(transform(node.get(index), path + "[" + index + "]", fieldName));
            }
            return result;
        }
        if (node.isNull()) return node.deepCopy();
        if (node.isBoolean()) return BooleanNode.valueOf(!node.booleanValue());
        if (node.isIntegralNumber()) return mockIntegral(node, fieldName);
        if (node.isFloatingPointNumber()) return mockDecimal(node, fieldName);
        if (node.isTextual()) return TextNode.valueOf(mockText(node.asText(), fieldName, path));
        return node.deepCopy();
    }

    private JsonNode mockIntegral(JsonNode node, String fieldName) {
        long source = node.longValue();
        long delta = Math.max(1L, Math.min(Math.abs(source) / 5 + 1, 10_000L));
        long candidate = source >= 0 ? source + randomLong(1, delta + 1) : source - randomLong(1, delta + 1);
        if (node.isInt()) return IntNode.valueOf((int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, candidate)));
        return LongNode.valueOf(candidate);
    }

    private JsonNode mockDecimal(JsonNode node, String fieldName) {
        BigDecimal source = node.decimalValue();
        int scale = Math.max(0, source.scale());
        BigDecimal factor = BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(0.82, 1.24));
        BigDecimal candidate = source.multiply(factor).add(BigDecimal.valueOf(0.01)).setScale(scale, RoundingMode.HALF_UP);
        if (candidate.compareTo(source) == 0) candidate = candidate.add(BigDecimal.ONE.movePointLeft(scale));
        return node.isDouble() || node.isFloat()
                ? DoubleNode.valueOf(candidate.doubleValue())
                : DecimalNode.valueOf(candidate);
    }

    private String mockText(String source, String fieldName, String path) {
        String name = fieldName.toLowerCase(Locale.ROOT);
        if (source.isEmpty()) return source;
        if (UUID_PATTERN.matcher(source).matches()) return UUID.randomUUID().toString();
        if (EMAIL_PATTERN.matcher(source).matches() || name.contains("email")) return mockEmail(source);
        if (looksLikeDateTime(source)) return mockDateTime(source);
        if (looksLikeDate(source)) return mockDate(source);
        if (source.matches("^https?://.*") || name.contains("url") || name.contains("website")) return mockUrl(source);
        if (name.contains("phone") || name.contains("mobile") || source.matches("^\\+?[0-9() .-]{7,}$")) return replaceDigits(source);
        if (name.equals("firstname") || name.equals("first_name") || name.equals("givenname")) return pickDifferent(FIRST_NAMES, source);
        if (name.equals("lastname") || name.equals("last_name") || name.equals("surname")) return pickDifferent(LAST_NAMES, source);
        if (name.equals("name") || name.equals("fullname") || name.equals("full_name")) {
            return pick(FIRST_NAMES) + " " + pick(LAST_NAMES);
        }
        if (name.contains("city")) return preserveCase(pickDifferent(CITIES, source), source);
        if (name.contains("country")) return preserveCase(pickDifferent(COUNTRIES, source), source);
        if (name.contains("currency")) return preserveCase(pickDifferent(CURRENCIES, source), source);
        if (name.contains("status") || name.equals("state")) return preserveCase(pickDifferent(STATUSES, source), source);
        if (name.contains("address") || name.contains("street")) return (100 + randomLong(1, 800)) + " Example Street";
        if (name.equals("id") || name.endsWith("id") || name.endsWith("_id")) return mockIdentifier(source);
        return preserveCase(source + " sample", source);
    }

    private String mockEmail(String source) {
        Matcher matcher = EMAIL_PATTERN.matcher(source);
        String local = matcher.matches() ? matcher.group(1).replaceAll("[^A-Za-z0-9._-]", "") : "user";
        if (local.isBlank()) local = "user";
        return local + ".mock" + randomLong(10, 999) + "@example.com";
    }

    private String mockUrl(String source) {
        String scheme = source.toLowerCase(Locale.ROOT).startsWith("http://") ? "http://" : "https://";
        return scheme + "example.org/resource/" + randomLong(100, 9999);
    }

    private String mockIdentifier(String source) {
        if (source.matches("\\d+")) return replaceDigits(source);
        Matcher matcher = Pattern.compile("^(.*?)(\\d+)$").matcher(source);
        if (matcher.matches()) return matcher.group(1) + replaceDigits(matcher.group(2));
        return source.length() <= 6 ? "MOCK" + randomLong(10, 999) : UUID.randomUUID().toString().substring(0, Math.min(12, source.length()));
    }

    private String replaceDigits(String value) {
        StringBuilder result = new StringBuilder();
        boolean changed = false;
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (Character.isDigit(character)) {
                char replacement = (char) ('0' + ThreadLocalRandom.current().nextInt(10));
                if (replacement != character) changed = true;
                result.append(replacement);
            } else {
                result.append(character);
            }
        }
        if (!changed) {
            Matcher matcher = DIGITS.matcher(result);
            if (matcher.find()) result.setCharAt(matcher.start(), result.charAt(matcher.start()) == '9' ? '8' : '9');
        }
        return result.toString();
    }

    private boolean looksLikeDate(String value) {
        return value.matches("^\\d{4}-\\d{2}-\\d{2}$");
    }

    private boolean looksLikeDateTime(String value) {
        return value.matches("^\\d{4}-\\d{2}-\\d{2}T.+");
    }

    private String mockDate(String source) {
        try {
            return LocalDate.parse(source).plusDays(randomLong(3, 90)).toString();
        } catch (DateTimeParseException ignored) {
            return LocalDate.now().plusDays(randomLong(3, 90)).toString();
        }
    }

    private String mockDateTime(String source) {
        try {
            return OffsetDateTime.parse(source).plusDays(randomLong(2, 45)).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            try {
                return Instant.parse(source).plusSeconds(randomLong(86_400, 2_592_000)).toString();
            } catch (DateTimeParseException secondIgnored) {
                return OffsetDateTime.now(ZoneOffset.UTC).plusDays(7).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            }
        }
    }

    private String preserveCase(String value, String source) {
        if (source.equals(source.toUpperCase(Locale.ROOT))) return value.toUpperCase(Locale.ROOT);
        if (source.equals(source.toLowerCase(Locale.ROOT))) return value.toLowerCase(Locale.ROOT);
        return value;
    }

    private String pickDifferent(List<String> values, String source) {
        return values.stream().filter(value -> !value.equalsIgnoreCase(source)).findAny().orElse(values.get(0));
    }

    private String pick(List<String> values) {
        return values.get(ThreadLocalRandom.current().nextInt(values.size()));
    }

    private long randomLong(long origin, long bound) {
        return bound <= origin ? origin : ThreadLocalRandom.current().nextLong(origin, bound);
    }

    private String child(String parent, String name) {
        return "$".equals(parent) ? name : parent + "." + name;
    }
}
