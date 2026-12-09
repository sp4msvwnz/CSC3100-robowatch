package com.robowatch.arm;

import org.junit.jupiter.api.Test;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;



class ArmStateTest {

	@Test 
	void constainsAllRequiredStates() {
		EnumSet<ArmState> expected = EnumSet.of(
				ArmState.IDLE,
				ArmState.OBJECT_DETECTED,
				ArmState.PICKING_UP,
				ArmState.PLACING,
				ArmState.STOPPED
				);

		assertEquals(expected, EnumSet.allOf(ArmState.class));
	}

	@Test
	void resolvesStateByName() {
		assertEquals(ArmState.IDLE, ArmState.valueOf("IDLE"));
		assertEquals(ArmState.OBJECT_DETECTED, ArmState.valueOf("OBJECT_DETECTED"));
	}
}
