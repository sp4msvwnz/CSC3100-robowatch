package com.robowatch.common;

import com.robowatch.arm.ArmState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.lang.Double;
import java.util.ArrayList;
import java.util.List;

/**
 * I will implement or create a small testing section that will will
 * @parm simulates
 * the values of a simulator that will be implemented in future coding...
 * During this integration I would create testing that relates to 
 * `RobotStatusStore.java` and the _observer_ pattern
 * 
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */

public class RobotStatusIntegrationTest {

	@Test /** this test would simulate update/readings */
	void simulatedReadingUpdatesSharedStatus() {
		RobotStatusStore store = new RobotStatusStore();
		List<RobotStatus> received = new ArrayList<>();
		store.addObserver(received::add);
		Instant timestamp = Instant.now();
		store.updateStatus(12.5, 24.5, true, ArmState.OBJECT_DETECTED, SafetyState.NORMAL,
				timestamp);
		RobotStatus current = store.getStatus();

		assertEquals(12.5, current.getDistance());
		assertEquals(24.5, current.getTemperature());
		assertTrue(current.isObjectDetected());
		assertEquals(ArmState.OBJECT_DETECTED, current.getArmState());
		assertEquals(SafetyState.NORMAL, current.getSafetyState());
		assertEquals(timestamp, current.getTimestamp());
		assertEquals(1, received.size());
		assertEquals(24.5, received.get(0).getTemperature());
	}
}		

