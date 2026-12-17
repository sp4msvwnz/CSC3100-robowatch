
package com.robowatch.temperature;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import com.robowatch.common.SafetyState;
import com.robowatch.integration.SimulatedArmController;
import com.robowatch.pickup.PickupSafetyMonitor;
import com.robowatch.pickup.PickupSafetyValidator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
/** 
 * TESTING THE SAFETY DECISIONS
 * @author: Diego Martinez Parra
 * @version: 1.0
 *
 */


class TemperatureSafetyDecisionTest {

	private final TemperatureSafetyDecision decision = new TemperatureSafetyDecision(
			new TemperatureSafetyLimits(38.0, 40.0));

    	@Test
    	void returnsNormalForSafeTemperatures() {
        	assertEquals(SafetyState.NORMAL, decision.evaluate(25.0));
        	assertEquals(SafetyState.NORMAL, decision.evaluate(38.0));
        	assertEquals(SafetyState.NORMAL, decision.evaluate(-5.0));
    	}

    	@Test
    	void returnsWarningForWarningTemperatures() {
        	assertEquals(SafetyState.WARNING, decision.evaluate(39.0));
        	assertEquals(SafetyState.WARNING, decision.evaluate(40.0));
    	}

    	@Test
    	void returnsStoppedForCriticalTemperatures() {
        	assertEquals(SafetyState.STOPPED, decision.evaluate(41.0));
        	assertEquals(SafetyState.STOPPED, decision.evaluate(85.0));
    	}

    	@Test
    	void stopsArmAtCriticalTemperature() {
        	TestArm arm = new TestArm();

        	SafetyState result = decision.evaluateAndApply(41.0, arm);

        	assertEquals(SafetyState.STOPPED, result);
        	assertEquals(ArmState.STOPPED, arm.getState());
    	}

    	@Test
    	void keepsArmRunningBelowCriticalLimit() {
        	TestArm arm = new TestArm();

        	SafetyState result = decision.evaluateAndApply(39.0, arm);

        	assertEquals(SafetyState.WARNING, result);
        	assertEquals(ArmState.IDLE, arm.getState());
    	}

    	@Test
    	void rejectsInvalidTemperatures() {
        	assertThrows(IllegalArgumentException.class,
                	() -> decision.evaluate(Double.NaN));

        	assertThrows(IllegalArgumentException.class,
                	() -> decision.evaluate(Double.POSITIVE_INFINITY));
    	}

    	@Test
    	void rejectsInvalidLimits() {
        	assertThrows(IllegalArgumentException.class,
                	() -> new TemperatureSafetyLimits(40.0, 38.0));

        	assertThrows(IllegalArgumentException.class,
                	() -> new TemperatureSafetyLimits(40.0, 40.0));
    	}

    	private static final class TestArm implements ArmController {

        	private ArmState state = ArmState.IDLE;

        	@Override
        	public ArmState getState() {

            		return state;
        	}

        	@Override
        	public boolean transitionTo(ArmState next) {

            	state = next;
            	return true;
        	}
    	}

	@Test
	void criticalTemperatureStopsSimulatedArm() {
		com.robowatch.integration.SimulatedArmController arm = 
			new com.robowatch.integration.SimulatedArmController();

		SafetyState result = decision.evaluateAndApply(41.0, arm);

		assertEquals(SafetyState.STOPPED, result);
		assertEquals(ArmState.STOPPED, arm.getState());
	}

	@Test 
	void overheatingStopsArmThroughExistingWorkflowMonitor() {
		SimulatedArmController arm = new SimulatedArmController();

		PickupSafetyMonitor monitor = new PickupSafetyMonitor(arm,
				new PickupSafetyValidator(40.0));

		monitor.check(null, false, 41.0, true);

		assertEquals(ArmState.STOPPED, arm.getState());
	}

	@Test
	void temperatureAtCriticalThresholdDoesNotStopArm() {
		SimulatedArmController arm = new SimulatedArmController();

		PickupSafetyMonitor monitor = new PickupSafetyMonitor(
				arm, new PickupSafetyValidator(40.0));
		monitor.check(null, false, 40.0, true);

		assertEquals(ArmState.IDLE, arm.getState());

	}


}
