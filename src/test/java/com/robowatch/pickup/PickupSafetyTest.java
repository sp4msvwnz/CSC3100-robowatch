package com.robowatch.pickup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import org.junit.jupiter.api.Test;

/**
 * Tests pickup safety validation and monitoring.
 *
 * @author Omar C
 */
class PickupSafetyTest {
    @Test
    void acceptsOnlyCurrentSafeConditions() {
        PickupSafetyValidator validator = new PickupSafetyValidator(40);
        assertEquals(PickupRejection.NONE, validator.evaluate(true, true, 40.0, true));
        assertEquals(PickupRejection.OBJECT_OUT_OF_RANGE, validator.evaluate(false, true, 20.0, true));
        assertEquals(PickupRejection.PROXIMITY_UNAVAILABLE, validator.evaluate(true, false, 20.0, true));
        assertEquals(PickupRejection.TEMPERATURE_UNAVAILABLE, validator.evaluate(true, true, null, true));
        assertEquals(PickupRejection.TEMPERATURE_UNAVAILABLE, validator.evaluate(true, true, 20.0, false));
        assertEquals(PickupRejection.OVERHEATING, validator.evaluate(true, true, 40.1, true));
    }

    @Test
    void unsafeChangeStopsAnActivePickupAndReportsFailedStop() {
        class FakeArm implements ArmController {
            ArmState state = ArmState.PICKING_UP;
            boolean accepts = true;
            public ArmState getState() { return state; }
            public boolean transitionTo(ArmState next) {
                if (!accepts) return false;
                state = next;
                return true;
            }
        }
        FakeArm arm = new FakeArm();
        PickupSafetyMonitor monitor = new PickupSafetyMonitor(arm, new PickupSafetyValidator(40));
        assertEquals(PickupRejection.NONE, monitor.check(true, true, 20.0, true));
        assertEquals(PickupRejection.OVERHEATING, monitor.check(true, true, 41.0, true));
        assertEquals(ArmState.STOPPED, arm.state);
        arm.state = ArmState.PICKING_UP;
        arm.accepts = false;
        assertThrows(IllegalStateException.class, () -> monitor.check(null, false, null, false));
    }

    @Test
    void usesSuppliedTemperatureStrategy() {
        PickupSafetyValidator validator = new PickupSafetyValidator(40, (temperature, threshold) -> temperature >= threshold);
        assertEquals(PickupRejection.OVERHEATING, validator.evaluate(true, true, 40.0, true));
    }
}
