package com.robowatch.mqtt;

/**
 * Stores MQTT sensor readings and connection status; null readings are unavailable.
 *
 * @author Omar C
 */
public record RobotStatus(Double proximity, Double temperatureC, boolean connected,
                          long proximityRevision, long temperatureRevision) {
    public RobotStatus {
        if ((proximity != null && (!Double.isFinite(proximity) || proximity < 0))
                || (temperatureC != null && !Double.isFinite(temperatureC))
                || proximityRevision < 0 || temperatureRevision < 0) {
            throw new IllegalArgumentException("Invalid sensor reading");
        }
    }

    public static RobotStatus unavailable() {
        return new RobotStatus(null, null, false, 0, 0);
    }
}