package com.robowatch.temperature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SafetyMonitorTest {
    private final SafetyMonitor monitor =
            new SafetyMonitor(75, new ThresholdAlertStrategy());

    @Test
    void readingBelowThresholdReturnsFalse() {
        assertFalse(monitor.isOverheating(74));
    }

    @Test
    void readingEqualToThresholdReturnsFalse() {
        assertFalse(monitor.isOverheating(75));
    }

    @Test
    void readingAboveThresholdReturnsTrue() {
        assertTrue(monitor.isOverheating(85));
    }
}
