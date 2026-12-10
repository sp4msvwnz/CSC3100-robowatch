package com.robowatch.pickup;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import java.util.Objects;

/** Call after each safety update; no sensor or arm is started by this class. */
public final class PickupSafetyMonitor {
    private final ArmController arm;
    private final PickupSafetyValidator validator;

    public PickupSafetyMonitor(ArmController arm, PickupSafetyValidator validator) {
        this.arm = Objects.requireNonNull(arm, "arm");
        this.validator = Objects.requireNonNull(validator, "validator");
    }

    public PickupRejection check(Boolean objectInRange, boolean proximityCurrent,
                                 Double temperatureC, boolean temperatureCurrent) {
        PickupRejection result = validator.evaluate(objectInRange, proximityCurrent, temperatureC, temperatureCurrent);
        if (result != PickupRejection.NONE && arm.getState() == ArmState.PICKING_UP
                && !arm.transitionTo(ArmState.STOPPED)) {
            throw new IllegalStateException("Could not stop the arm after an unsafe pickup condition");
        }
        return result;
    }
}