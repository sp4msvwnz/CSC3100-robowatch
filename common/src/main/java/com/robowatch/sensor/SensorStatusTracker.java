package com.robowatch.sensor;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Tracks the freshness of validated readings from one sensor.
 *
 * @author Omar C
 */
public final class SensorStatusTracker {
    private final Duration staleAfter;
    private SensorReading lastReading;

    public SensorStatusTracker(Duration staleAfter) {
        this.staleAfter = Objects.requireNonNull(staleAfter, "staleAfter");
        if (staleAfter.isNegative() || staleAfter.isZero()) {
            throw new IllegalArgumentException("Staleness interval must be positive");
        }
    }

    public synchronized void accept(SensorReading reading) {
        Objects.requireNonNull(reading, "reading");
        if (lastReading != null && reading.receivedAt().isBefore(lastReading.receivedAt())) {
            throw new IllegalArgumentException("Reading is older than the last reading");
        }
        lastReading = reading;
    }

    public synchronized SensorReading lastReading() {
        return lastReading;
    }

    public synchronized void clear() {
        lastReading = null;
    }

    public synchronized SensorReadingStatus status(Instant now, boolean connected) {
        Objects.requireNonNull(now, "now");
        if (!connected || lastReading == null || now.isBefore(lastReading.receivedAt())) {
            return SensorReadingStatus.UNAVAILABLE;
        }
        return Duration.between(lastReading.receivedAt(), now).compareTo(staleAfter) >= 0
                ? SensorReadingStatus.STALE : SensorReadingStatus.CURRENT;
    }
}