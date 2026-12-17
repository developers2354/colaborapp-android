package com.coppel.rhconecta.dev.business.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Map;

public final class HolidayApiErrorParser {

    private static final String[] MESSAGE_KEYS = {
            "description",
            "detail",
            "userMessage",
            "des_mensaje",
            "message"
    };

    private HolidayApiErrorParser() {
    }

    public static String extractMessage(JsonElement responseElement) {
        if (responseElement == null || responseElement.isJsonNull()) {
            return "";
        }

        for (String key : MESSAGE_KEYS) {
            String value = findStringValue(responseElement, key);
            if (!value.isEmpty()) {
                return formatForDisplay(value);
            }
        }
        return "";
    }

    static String formatForDisplay(String value) {
        if (value == null) {
            return "";
        }

        String message = value.trim()
                .replaceAll("\\s*\\([A-Z]{2,}-\\d+\\)", "")
                .replaceAll("(?i)\\s*Details\\s*:\\s*", "\n\n")
                .replaceAll(
                        "(?i)Elimine o actualice las siguientes fechas de esta ausencia\\s*:\\s*",
                        "Fechas en conflicto: "
                )
                .replaceAll("(?i)Algunas fechas de esta ausencia", "Algunas fechas seleccionadas")
                .replaceAll("[\\t\\x0B\\f\\r ]+", " ")
                .replaceAll(" *\\n+ *", "\n\n")
                .trim();

        return message;
    }

    private static String findStringValue(JsonElement element, String targetKey) {
        if (element == null || element.isJsonNull()) {
            return "";
        }

        if (element.isJsonObject()) {
            JsonObject jsonObject = element.getAsJsonObject();
            JsonElement directValue = jsonObject.get(targetKey);
            if (isUsableString(directValue)) {
                return directValue.getAsString().trim();
            }

            for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                String nestedValue = findStringValue(entry.getValue(), targetKey);
                if (!nestedValue.isEmpty()) {
                    return nestedValue;
                }
            }
        } else if (element.isJsonArray()) {
            JsonArray jsonArray = element.getAsJsonArray();
            for (JsonElement item : jsonArray) {
                String nestedValue = findStringValue(item, targetKey);
                if (!nestedValue.isEmpty()) {
                    return nestedValue;
                }
            }
        }

        return "";
    }

    private static boolean isUsableString(JsonElement value) {
        return value != null
                && !value.isJsonNull()
                && value.isJsonPrimitive()
                && value.getAsJsonPrimitive().isString()
                && !value.getAsString().trim().isEmpty();
    }
}
