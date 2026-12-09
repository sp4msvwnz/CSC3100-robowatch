package com.robowatch.temperature;

public final class ThresholdAlertStrategy implements TemperatureAlertStrategy {
    @Override
    public boolean isOverheating(double temperatureC, double thresholdC) {
        return temperatureC > thresholdC;
    }
}


