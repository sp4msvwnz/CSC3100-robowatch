package com.robowatch.sensor;

/**
 * Validates and creates proximity and temperature readings.
 *
 * @author Omar C
 */
public final class SensorDataValidator {
    private SensorDataValidator() {
    }

    public static SensorReading proximity(double value, java.time.Instant receivedAt) {
        if (value < 0) {
            throw new IllegalArgumentException("Proximity cannot be negative");
        }
        return new SensorReading(value, receivedAt);
    }

    public static SensorReading temperature(double value, java.time.Instant receivedAt) {
        return new SensorReading(value, receivedAt);
    }
}