package com.robowatch.arm;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


class TranstionsRulesTest {
	private final ArmTransitionPolicy policy = new TransitionsRules();


	@Test
	void allowsNormalWorkflow() {
		assertTrue(policy.isAllowed(ArmState.IDLE, ArmState.OBJECT_DETECTED));
		
		assertTrue(policy.isAllowed(ArmState.OBJECT_DETECTED, ArmState.PICKING_UP));

		assertTrue(policy.isAllowed(ArmState.PICKING_UP, ArmState.PLACING));

		assertTrue(policy.isAllowed(ArmState.PLACING, ArmState.IDLE));
	}

	@Test
	void allowsReturningToIdle() {
		assertTrue(policy.isAllowed(ArmState.OBJECT_DETECTED, ArmState.IDLE));

		assertTrue(policy.isAllowed(ArmState.STOPPED, ArmState.IDLE));
	}

	@Test
	void allowsStoppingFromActiveStates() {
		for (ArmState state : ArmState.values()) {
			if (state != ArmState.STOPPED) {
				assertTrue(policy.isAllowed(state, ArmState.STOPPED),
						"Should allow stopping from " + state);
			}
		}
	}

	@Test
	void rejectsInvalidTransitions() {
		assertFalse(policy.isAllowed(ArmState.IDLE, ArmState.PLACING));

		assertFalse(policy.isAllowed(ArmState.IDLE, ArmState.PICKING_UP));

		assertFalse(policy.isAllowed(ArmState.STOPPED, ArmState.PICKING_UP));

		assertFalse(policy.isAllowed(ArmState.PLACING, ArmState.OBJECT_DETECTED));
	}

	@Test
	void rejectsSameStateTransitions() {
		for (ArmState state : ArmState.values()) {
			assertFalse(policy.isAllowed(state, state),
					"should reject repeated state: " + state);
		}
	}

	@Test
	void rejectsNullStates() {
		assertFalse(policy.isAllowed(null, ArmState.IDLE));

		assertFalse(policy.isAllowed(ArmState.IDLE, null));

		assertFalse(policy.isAllowed(null, null));
	}

}
