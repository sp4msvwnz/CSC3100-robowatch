package com.robowatch.integration;

import com.robowatch.dashboard.DashboardStatus;
import com.robowatch.sensor.SensorReading;
import com.robowatch.sensor.SensorReadingStatus;
import com.robowatch.sensor.SensorSnapshot;

/**
 * Converts sensor snapshots into dashboard status updates.
 *
 * @author Omar C
 */
public final class DashboardStatusAdapter {
    private DashboardStatusAdapter() {
    }

    public static DashboardStatus from(SensorSnapshot snapshot) {
        return new DashboardStatus(value(snapshot.proximity()), value(snapshot.temperature()),
                snapshot.objectDetected(), snapshot.detectionCount(), snapshot.connected(),
                state(snapshot.proximityStatus()), state(snapshot.temperatureStatus()));
    }

    private static Double value(SensorReading reading) {
        return reading == null ? null : reading.value();
    }

    private static DashboardStatus.ReadingState state(SensorReadingStatus status) {
        return switch (status) {
            case CURRENT -> DashboardStatus.ReadingState.CURRENT;
            case STALE -> DashboardStatus.ReadingState.STALE;
            case UNAVAILABLE -> DashboardStatus.ReadingState.UNAVAILABLE;
        };
    }
}
