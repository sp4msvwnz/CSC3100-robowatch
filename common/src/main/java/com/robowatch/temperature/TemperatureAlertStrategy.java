package com.robowatch.temperature;

public interface TemperatureAlertStrategy {
    boolean isOverheating(double temperatureC, double thresholdC);
}


