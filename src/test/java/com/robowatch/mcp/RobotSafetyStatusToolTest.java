
package com.robowatch.mcp;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.robowatch.arm.ArmState;
import com.robowatch.common.RobotStatusStore;
import com.robowatch.common.SafetyState;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Story #16 - Tasks #50 and #51.
 */
class RobotSafetyStatusToolTest {

    @Test
    void reportsNoSensorDataBeforeAnyReading() {

        RobotSafetyStatusTool tool =
                new RobotSafetyStatusTool(
                        new RobotStatusStore());

        JsonObject response = JsonParser.parseString(
                tool.getRobotSafetyStatus()).getAsJsonObject();

        assertEquals(
                "NO_SENSOR_DATA",
                response.get("status").getAsString());

        assertTrue(response.get("temperatureC").isJsonNull());
        assertTrue(response.get("distance").isJsonNull());
        assertTrue(response.get("objectDetected").isJsonNull());

        assertEquals(
                "UNKNOWN",
                response.get("armState").getAsString());

        assertEquals(
                "UNKNOWN",
                response.get("safetyState").getAsString());
    }

    @Test
    void returnsLatestRobotStatusInsteadOfFixedValues() {

        RobotStatusStore store = new RobotStatusStore();
        RobotSafetyStatusTool tool =
                new RobotSafetyStatusTool(store);

        // First live-status snapshot.
        store.updateStatus(
                5.0,
                39.0,
                true,
                ArmState.OBJECT_DETECTED,
                SafetyState.WARNING,
                Instant.parse("2026-12-17T18:00:00Z"));

        tool.updatePublishedArmState(
                ArmState.OBJECT_DETECTED);

        JsonObject first = JsonParser.parseString(
                tool.getRobotSafetyStatus()).getAsJsonObject();

        assertEquals(
                5.0, first.get("distance").getAsDouble());

        assertEquals(
                39.0, first.get("temperatureC").getAsDouble());

        assertTrue(first.get("objectDetected").getAsBoolean());

        assertEquals(
                "WARNING",
                first.get("safetyState").getAsString());

        assertEquals(
                "OBJECT_DETECTED",
                first.get("armState").getAsString());

        // A new snapshot must replace the old values.
        store.updateStatus(
                15.0,
                35.0,
                false,
                ArmState.IDLE,
                SafetyState.NORMAL,
                Instant.parse("2026-12-17T18:01:00Z"));

        tool.updatePublishedArmState(ArmState.IDLE);

        JsonObject second = JsonParser.parseString(
                tool.getRobotSafetyStatus()).getAsJsonObject();

        assertEquals(
                15.0, second.get("distance").getAsDouble());

        assertEquals(
                35.0, second.get("temperatureC").getAsDouble());

        assertFalse(second.get("objectDetected").getAsBoolean());

        assertEquals(
                "NORMAL",
                second.get("safetyState").getAsString());

        assertEquals(
                "IDLE",
                second.get("armState").getAsString());
    }
}

