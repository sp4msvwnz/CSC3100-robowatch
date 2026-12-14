package com.robowatch.temperature;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TemperatureStatusTest {
    @Test
    void convertsOverheatingStatusToJson() {
        TemperatureStatus status =
                new TemperatureStatus(85.0, 75.0, true, "STOPPED");

        JsonObject json = JsonParser.parseString(status.toJson())
                .getAsJsonObject();

        assertEquals(85.0, json.get("temperatureC").getAsDouble());
        assertEquals(75.0, json.get("thresholdC").getAsDouble());
        assertTrue(json.get("overheating").getAsBoolean());
        assertEquals("STOPPED", json.get("armStatus").getAsString());
    }
}
