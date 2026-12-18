package com.robowatch.pickup;

import com.robowatch.arm.ArmController;
import com.robowatch.temperature.SafetyMonitor;
import com.robowatch.temperature.TemperatureAlertStrategy;
import com.robowatch.temperature.ThresholdAlertStrategy;

/**
 * Evaluates whether current sensor conditions allow a pickup.
 *
 * @author Omar C
 */
public final class PickupSafetyValidator {
    private final SafetyMonitor temperatureSafety;

    public PickupSafetyValidator(double temperatureThresholdC) {
        this(temperatureThresholdC, new ThresholdAlertStrategy());
    }

    public PickupSafetyValidator(double temperatureThresholdC, TemperatureAlertStrategy strategy) {
        this.temperatureSafety = new SafetyMonitor(temperatureThresholdC, strategy);
    }

    public PickupRejection evaluate(Boolean objectInRange, boolean proximityCurrent,
                                    Double temperatureC, boolean temperatureCurrent) {
        if (!proximityCurrent || objectInRange == null) {
            return PickupRejection.PROXIMITY_UNAVAILABLE;
        }
        if (!objectInRange) {
            return PickupRejection.OBJECT_OUT_OF_RANGE;
        }
        if (!temperatureCurrent || temperatureC == null || !Double.isFinite(temperatureC)) {
            return PickupRejection.TEMPERATURE_UNAVAILABLE;
        }
        return temperatureSafety.isOverheating(temperatureC) ? PickupRejection.OVERHEATING : PickupRejection.NONE;
    }
// Uses the configured temperature threshold to stop the arm if it overheats. (added by @author Tommy Phan
    public boolean stopIfOverheating(double temperatureC, ArmController arm) {
    return temperatureSafety.stopIfOverheating(temperatureC, arm);
}
}
