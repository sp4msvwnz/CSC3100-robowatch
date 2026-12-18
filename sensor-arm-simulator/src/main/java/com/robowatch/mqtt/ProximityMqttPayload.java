
package com.robowatch.mqtt;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Sprint 1 - Task #25.
 * Validates timestamped proximity MQTT messages.
 * @author: Diego MArtinez Parra
 * @Versino:1.0
 */

public record ProximityMqttPayload(
        double distance,
        boolean objectDetected,
        Instant timestamp) {

    public ProximityMqttPayload {
        if (!Double.isFinite(distance) || distance < 0) {
            throw new IllegalArgumentException(
                    "Distance must be finite and nonnegative");
        }

        Objects.requireNonNull(timestamp, "timestamp");
    }

    public static ProximityMqttPayload parse(String payload) {

        if (payload == null || payload.isBlank()) {
            throw new IllegalArgumentException(
                    "Proximity payload must not be empty");
        }

        final JsonElement root;

        try {
            root = JsonParser.parseString(payload);
        } catch (RuntimeException error) {
            throw new IllegalArgumentException(
                    "Invalid proximity JSON", error);
        }

        if (!root.isJsonObject()) {
            throw new IllegalArgumentException(
                    "Proximity payload must be an object");
        }

        JsonObject object = root.getAsJsonObject();

        JsonElement distance = object.get("distance");
        JsonElement detected = object.get("objectDetected");
        JsonElement timestamp = object.get("timestamp");

        if (object.size() != 3
                || distance == null
                || detected == null
                || timestamp == null
                || !distance.isJsonPrimitive()
                || !distance.getAsJsonPrimitive().isNumber()
                || !detected.isJsonPrimitive()
                || !detected.getAsJsonPrimitive().isBoolean()
                || !timestamp.isJsonPrimitive()
                || !timestamp.getAsJsonPrimitive().isString()) {

            throw new IllegalArgumentException(
                    "Invalid proximity message fields");
        }

        try {
            return new ProximityMqttPayload(
                    distance.getAsDouble(),
                    detected.getAsBoolean(),
                    Instant.parse(timestamp.getAsString()));

        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException(
                    "Invalid proximity timestamp", error);
        }
    }
}

