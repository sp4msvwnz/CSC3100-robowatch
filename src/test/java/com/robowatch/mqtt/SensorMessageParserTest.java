package com.robowatch.mqtt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Tests parsing and validation of sensor message payloads.
 *
 * @author Omar C
 */
class SensorMessageParserTest {
    @Test
    void parsesNumericValueFromJsonSensorPayload() {
        assertEquals(39.5, SensorMessageParser.parseValue("{\"value\":39.5}"));
    }

    @Test
    void rejectsMalformedMissingNonNumericAndNonFiniteValues() {
        for (String payload : new String[]{"", "{", "[]", "{}", "{\"value\":\"39\"}",
                "{\"value\":NaN}", "{\"value\":1e999}", "{\"value\":39,\"unit\":\"C\"}"}) {
            assertThrows(IllegalArgumentException.class, () -> SensorMessageParser.parseValue(payload), payload);
        }
    }
}
