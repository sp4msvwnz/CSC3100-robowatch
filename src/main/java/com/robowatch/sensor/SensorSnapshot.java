package com.robowatch.sensor;

import java.util.Objects;

/** A point-in-time view; retained readings are not necessarily current. */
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
