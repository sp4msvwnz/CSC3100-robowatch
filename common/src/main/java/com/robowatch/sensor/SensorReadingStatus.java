package com.robowatch.sensor;

/**
 * Identifies whether a sensor reading is current, stale, or unavailable.
 *
 * @author Omar C
 */
public enum SensorReadingStatus {
    CURRENT,
    STALE,
    UNAVAILABLE
}