package com.robowatch.temperature;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests when SafetyMonitor requests that the simulated arm stop.
 */
class OverheatingStopTest {

    /**
     * A test arm that records stop requests.
     * It starts in IDLE and changes state when requested.
     */
    private static class TestArm implements ArmController {
        private ArmState state = ArmState.IDLE;
        private int stopRequests = 0;

        @Override
        public ArmState getState() {
            return state;
        }

        @Override
        public boolean transitionTo(ArmState nextState) {
            // Count each request to enter the STOPPED state.
            if (nextState == ArmState.STOPPED) {
                stopRequests++;
            }

            state = nextState;
            return true;
        }
    }

    @Test
    void requestsStopOnlyAboveThreshold() {
        // Set the threshold to 75°C and create a fresh test arm.
        SafetyMonitor monitor =
                new SafetyMonitor(75.0, new ThresholdAlertStrategy());
        TestArm arm = new TestArm();

        // 74°C is below the threshold, so it should not request a stop.
        assertFalse(monitor.stopIfOverheating(74.0, arm));

        // 75°C equals the threshold, so it should not request a stop.
        assertFalse(monitor.stopIfOverheating(75.0, arm));

        // Confirm neither reading requested a stop or changed the arm state.
        assertEquals(0, arm.stopRequests);
        assertEquals(ArmState.IDLE, arm.getState());

        // 85°C is above the threshold, so the monitor should request a stop.
        assertTrue(monitor.stopIfOverheating(85.0, arm));

        // Confirm one stop was requested and the arm is now stopped.
        assertEquals(1, arm.stopRequests);
        assertEquals(ArmState.STOPPED, arm.getState());
    }

    @Test
    void doesNotRequestAnotherStopWhenAlreadyStopped() {
        // Set up the monitor and an arm that is already stopped.
        SafetyMonitor monitor =
                new SafetyMonitor(75.0, new ThresholdAlertStrategy());
        TestArm arm = new TestArm();
        arm.state = ArmState.STOPPED;

        // The reading is overheating, but the arm needs no additional stop.
        assertTrue(monitor.stopIfOverheating(85.0, arm));

        // Confirm no new stop was requested and the arm remains stopped.
        assertEquals(0, arm.stopRequests);
        assertEquals(ArmState.STOPPED, arm.getState());
    }
}
