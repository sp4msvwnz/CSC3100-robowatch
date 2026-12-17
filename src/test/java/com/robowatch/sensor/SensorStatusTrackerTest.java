package com.robowatch.sensor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/**
 * Tests sensor reading freshness and validation.
 *
 * @author Omar C
 */
class SensorStatusTrackerTest {
    @Test
    void tracksFreshnessAndPreservesLastValidReading() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        SensorStatusTracker tracker = new SensorStatusTracker(Duration.ofSeconds(10));
        assertEquals(SensorReadingStatus.UNAVAILABLE, tracker.status(now, true));
        SensorReading reading = SensorDataValidator.proximity(12, now);
        tracker.accept(reading);
        assertEquals(SensorReadingStatus.CURRENT, tracker.status(now.plusSeconds(9), true));
        assertEquals(SensorReadingStatus.STALE, tracker.status(now.plusSeconds(10), true));
        assertEquals(SensorReadingStatus.UNAVAILABLE, tracker.status(now.plusSeconds(1), false));
        assertThrows(IllegalArgumentException.class, () -> tracker.accept(SensorDataValidator.proximity(-1, now)));
        assertThrows(IllegalArgumentException.class, () -> tracker.accept(SensorDataValidator.temperature(Double.NaN, now)));
        assertThrows(IllegalArgumentException.class, () -> tracker.accept(SensorDataValidator.proximity(4, now.minusSeconds(1))));
        assertEquals(reading, tracker.lastReading());
        tracker.clear();
        assertEquals(SensorReadingStatus.UNAVAILABLE, tracker.status(now, true));
    }
}
