package com.robowatch.sensor;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a sensor value and its receipt time.
 *
 * @author Omar C
 */
public record SensorReading(double value, Instant receivedAt) {
    public SensorReading {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Sensor value must be finite");
        }
        Objects.requireNonNull(receivedAt, "receivedAt");
    }
}