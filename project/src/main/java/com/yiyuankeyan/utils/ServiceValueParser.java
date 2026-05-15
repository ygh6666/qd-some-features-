package com.yiyuankeyan.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ServiceValueParser {

    private ServiceValueParser() {
    }

    public static int parseInt(String value, int defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static Integer parseNullableInt(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    public static String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    public static Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static int asInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public static BigDecimal asDecimal(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static Boolean asBoolean(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    public static LocalDate asLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate date) {
            return date;
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.toLocalDate();
        }
        String text = String.valueOf(value).trim();
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text);
        } catch (Exception ex) {
            try {
                return LocalDateTime.parse(text.replace(" ", "T")).toLocalDate();
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    public static LocalDateTime asLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        if (value instanceof LocalDate date) {
            return date.atStartOfDay();
        }
        String text = String.valueOf(value).trim();
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDateTime.parse(text.replace(" ", "T"));
        } catch (Exception ex) {
            try {
                return LocalDate.parse(text).atStartOfDay();
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    public static boolean containsIgnoreCase(String source, String keyword) {
        if (!StringUtils.hasText(source) || !StringUtils.hasText(keyword)) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT));
    }

    public static <T> List<T> slice(List<T> data, int page, int pageSize) {
        if (data == null || data.isEmpty()) {
            return Collections.emptyList();
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(pageSize, 1);
        int from = (safePage - 1) * safeSize;
        if (from >= data.size()) {
            return Collections.emptyList();
        }
        int to = Math.min(from + safeSize, data.size());
        return data.subList(from, to);
    }

    public static List<Long> asLongList(Object value) {
        if (value instanceof List<?> list) {
            List<Long> result = new ArrayList<>();
            for (Object item : list) {
                Long id = asLong(item);
                if (id != null) {
                    result.add(id);
                }
            }
            return result;
        }
        return Collections.emptyList();
    }

    public static List<Map<String, Object>> readListMap(String json,
                                                        ObjectMapper objectMapper,
                                                        TypeReference<List<Map<String, Object>>> listMapType) {
        if (!StringUtils.hasText(json)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, listMapType);
        } catch (JsonProcessingException ex) {
            return new ArrayList<>();
        }
    }

    public static List<Map<String, Object>> readAnyToListMap(Object value,
                                                             ObjectMapper objectMapper,
                                                             TypeReference<List<Map<String, Object>>> listMapType) {
        if (value == null) {
            return new ArrayList<>();
        }
        if (value instanceof List<?> list) {
            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> mapItem) {
                    Map<String, Object> map = new LinkedHashMap<>();
                    mapItem.forEach((k, v) -> map.put(String.valueOf(k), v));
                    result.add(map);
                }
            }
            return result;
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            return readListMap(text, objectMapper, listMapType);
        }
        return new ArrayList<>();
    }
}
