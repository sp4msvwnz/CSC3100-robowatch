package com.robowatch.temperature;

import com.google.gson.Gson;
import java.util.Objects;

public record TemperatureStatus(
        double temperatureC,
        double thresholdC,
        boolean overheating,
        String armStatus
) {
    private static final Gson GSON = new Gson();

    public TemperatureStatus {
        Objects.requireNonNull(armStatus, "armStatus");
    }

    public String toJson() {
        return GSON.toJson(this);
    }
}
