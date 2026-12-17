package com.robowatch.mqtt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/**
 * Parses and validates numeric values from JSON sensor messages.
 *
 * @author Omar C
 */
public final class SensorMessageParser {
    private SensorMessageParser() {
    }

    public static double parseValue(String payload) {
        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException("Sensor payload must not be empty");
        }

        final JsonElement parsed;
        try {
            parsed = JsonParser.parseString(payload);
        } catch (JsonParseException error) {
            throw new IllegalArgumentException("Sensor payload must be valid JSON", error);
        }
        if (!parsed.isJsonObject()) {
            throw new IllegalArgumentException("Sensor payload must be a JSON object");
        }

        JsonObject object = parsed.getAsJsonObject();
        JsonElement value = object.get("value");
        if (object.size() != 1 || value == null
                || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Sensor payload must contain only one numeric value field");
        }

        double result = value.getAsDouble();
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Sensor value must be finite");
        }
        return result;
    }
}