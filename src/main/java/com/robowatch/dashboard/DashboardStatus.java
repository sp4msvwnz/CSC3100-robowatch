package com.robowatch.dashboard;

import java.util.Objects;

/**
 * Snapshot supplied by the workflow. Retained values may be stale or unavailable.
 *
 * @author Omar C
 */
public record DashboardStatus(Double proximity, Double temperatureC, Boolean objectDetected,
                              long detectionCount, boolean connected,
                              ReadingState proximityState, ReadingState temperatureState) {
    public enum ReadingState { CURRENT, STALE, UNAVAILABLE }

    public DashboardStatus {
        Objects.requireNonNull(proximityState, "proximityState");
        Objects.requireNonNull(temperatureState, "temperatureState");
        if ((proximity != null && (!Double.isFinite(proximity) || proximity < 0))
                || (temperatureC != null && !Double.isFinite(temperatureC))
                || detectionCount < 0
                || (proximity == null && proximityState != ReadingState.UNAVAILABLE)
                || (temperatureC == null && temperatureState != ReadingState.UNAVAILABLE)
                || (!connected && (proximityState != ReadingState.UNAVAILABLE
                        || temperatureState != ReadingState.UNAVAILABLE))
                || (proximityState != ReadingState.CURRENT && objectDetected != null)) {
            throw new IllegalArgumentException("Invalid dashboard reading or detection count");
        }
    }

    public static DashboardStatus unavailable() {
        return new DashboardStatus(null, null, null, 0, false,
                ReadingState.UNAVAILABLE, ReadingState.UNAVAILABLE);
    }
}