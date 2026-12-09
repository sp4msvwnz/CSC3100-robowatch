package com.robowatch.temperature;

import java.util.Objects;

public final class SafetyMonitor {
    private final double thresholdC;
    private final TemperatureAlertStrategy alertStrategy;

    public SafetyMonitor(double thresholdC, TemperatureAlertStrategy alertStrategy){
        if (!Double.isFinite(thresholdC)) {
            throw new IllegalArgumentException("Threshold must be a finite Celsius value.");
        }

        this.thresholdC = thresholdC;
        this.alertStrategy = Objects.requireNonNull(alertStrategy, "alertStrategy");
    }

    public boolean isOverheating(double temperatureC) {
        if (!Double.isFinite(temperatureC)){
            throw new IllegalArgumentException("Temperature must be a finite Celsius value.");
        }
        return alertStrategy.isOverheating(temperatureC, thresholdC);
    }
}


