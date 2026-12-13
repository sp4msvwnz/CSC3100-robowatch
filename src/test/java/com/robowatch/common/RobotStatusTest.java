/**
 * JUnit Testing of current Robot States
 *
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */
package com.robowatch.common;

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

}



