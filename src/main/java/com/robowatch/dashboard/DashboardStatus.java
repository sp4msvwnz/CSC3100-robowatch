package com.robowatch.dashboard;

import java.util.Objects;
import java.util.OptionalDouble;

public record DashboardStatus(
        OptionalDouble proximityCm,
        OptionalDouble temperatureC,
        boolean objectDetected,
        long detectionCount,
        boolean mqttConnected) {

    public DashboardStatus {
        Objects.requireNonNull(proximityCm, "proximityCm");
        Objects.requireNonNull(temperatureC, "temperatureC");
        if (proximityCm.isPresent()
                && (!Double.isFinite(proximityCm.getAsDouble()) || proximityCm.getAsDouble() < 0)) {
            throw new IllegalArgumentException("proximityCm must be a finite, non-negative value");
        }
        if (temperatureC.isPresent() && !Double.isFinite(temperatureC.getAsDouble())) {
            throw new IllegalArgumentException("temperatureC must be finite");
        }
        if (detectionCount < 0) {
            throw new IllegalArgumentException("detectionCount must be non-negative");
        }
    }

    public static DashboardStatus unavailable() {
        return new DashboardStatus(
                OptionalDouble.empty(),
                OptionalDouble.empty(),
                false,
                0,
                false);
    }
}
