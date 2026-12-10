package com.robowatch.dashboard;

/**
 * Snapshot supplied by a future sensor integration. Null readings are unavailable.
 */
public record DashboardStatus(Double proximity, Double temperatureC, Boolean objectDetected,
                              long detectionCount, boolean connected) {
    public DashboardStatus {
        if ((proximity != null && (!Double.isFinite(proximity) || proximity < 0))
                || (temperatureC != null && !Double.isFinite(temperatureC))
                || detectionCount < 0) {
            throw new IllegalArgumentException("Invalid dashboard reading or detection count");
        }
    }

    public static DashboardStatus unavailable() {
        return new DashboardStatus(null, null, null, 0, false);
    }
}