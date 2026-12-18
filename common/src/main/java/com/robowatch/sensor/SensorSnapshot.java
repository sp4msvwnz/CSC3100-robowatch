package com.robowatch.sensor;

import java.util.Objects;

/**
 * Captures sensor readings and their status at a point in time.
 * Retained readings are not necessarily current.
 *
 * @author Omar C
 */
public record SensorSnapshot(SensorReading proximity, SensorReadingStatus proximityStatus,
                             SensorReading temperature, SensorReadingStatus temperatureStatus,
                             boolean connected, Boolean objectDetected, long detectionCount) {
    public SensorSnapshot {
        Objects.requireNonNull(proximityStatus, "proximityStatus");
        Objects.requireNonNull(temperatureStatus, "temperatureStatus");
        if (detectionCount < 0
                || (proximity == null && proximityStatus != SensorReadingStatus.UNAVAILABLE)
                || (temperature == null && temperatureStatus != SensorReadingStatus.UNAVAILABLE)
                || (!connected && (proximityStatus != SensorReadingStatus.UNAVAILABLE
                        || temperatureStatus != SensorReadingStatus.UNAVAILABLE))
                || (proximityStatus != SensorReadingStatus.CURRENT && objectDetected != null)) {
            throw new IllegalArgumentException("Inconsistent sensor snapshot");
        }
    }
}
