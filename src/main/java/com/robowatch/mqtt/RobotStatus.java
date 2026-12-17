
package com.robowatch.mqtt;

import java.time.Instant;

/**
 * Stores MQTT sensor readings and connection status.
 *
 * @author Omar C
 */
public record RobotStatus(
        Double proximity,
        Double temperatureC,
        boolean connected,
        long proximityRevision,
        long temperatureRevision,
        Instant temperaturePublishedAt) {

    public RobotStatus {

        if ((proximity != null
                && (!Double.isFinite(proximity) || proximity < 0))
                || (temperatureC != null
                && !Double.isFinite(temperatureC))
                || proximityRevision < 0
                || temperatureRevision < 0) {

            throw new IllegalArgumentException(
                    "Invalid sensor reading");
        }

        if (temperatureC == null && temperaturePublishedAt != null) {
            throw new IllegalArgumentException(
                    "Temperature timestamp requires a temperature reading");
        }
    }

    public RobotStatus(
            Double proximity,
            Double temperatureC,
            boolean connected,
            long proximityRevision,
            long temperatureRevision) {

        this(proximity, temperatureC, connected,
                proximityRevision, temperatureRevision, null);
    }

    public static RobotStatus unavailable() {
        return new RobotStatus(
                null, null, false, 0, 0, null);
    }
}

