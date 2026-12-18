/**
 * JUnit Testing of current Robot States
 *
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */
package com.robowatch.common;
import java.time.Instant;
import com.robowatch.arm.ArmState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RobotStatusTest {
	
	@Test
	void testDefaultValues() {
		/* Create status */
		RobotStatus status = new RobotStatus();
		assertNull(status.getDistance());
		assertNull(status.getTemperature());
		assertFalse(status.isObjectDetected());

		assertEquals(ArmState.STOPPED, status.getArmState());
		assertEquals(SafetyState.WARNING, status.getSafetyState());
		
		assertNull(status.getTimestamp());
	}

	/* Testing Updates */

	@Test
	void testUpdateStatus() {
		RobotStatus status = new RobotStatus();
		Instant now = Instant.now();

		status.updateStatus(
				12.5,
			       	24.5, 
				true, 
				ArmState.OBJECT_DETECTED,
			       	SafetyState.NORMAL,
				now);
		assertEquals(12.5, status.getDistance());
		assertEquals(24.5, status.getTemperature());
		assertTrue(status.isObjectDetected());
		assertEquals(ArmState.OBJECT_DETECTED, status.getArmState());
		assertEquals(SafetyState.NORMAL, status.getSafetyState());
		assertEquals(now, status.getTimestamp());
	}
}



