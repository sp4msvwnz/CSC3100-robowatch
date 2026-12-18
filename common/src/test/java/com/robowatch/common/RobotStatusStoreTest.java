package com.robowatch.common;

import com.robowatch.arm.ArmState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.lang.Double;

/**
 * Junit testing is important to our implem,entation due to integrate a review of callback
 * Why? Junit testing allows to have controlled testing among methjods such as the upodateStates
 * `RobotStatus()` as well as other controll environemnt
 * 
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */

public class RobotStatusStoreTest {
	
	@Test /* lets begin with storing starting with safety defaults values */
	void testInitialStatus() {
		RobotStatusStore store = new RobotStatusStore();
		RobotStatus status = store.getStatus();

		assertNull(status.getDistance());
		assertNull(status.getTemperature());
		assertEquals(ArmState.STOPPED, status.getArmState());
		assertEquals(SafetyState.WARNING, status.getSafetyState());
	}

	@Test /** now status --> update --? saved or stored */
	void testUpdateStatus() {
		RobotStatusStore store = new RobotStatusStore();
		Instant now = Instant.now();

		store.updateStatus(
				12.5,
				24.5,
				true,
				ArmState.OBJECT_DETECTED,
				SafetyState.NORMAL,
				now);

		RobotStatus status = store.getStatus();

		assertEquals(Double.valueOf(12.5), status.getDistance());
		assertEquals(Double.valueOf(24.5), status.getTemperature());
		assertEquals(ArmState.OBJECT_DETECTED, status.getArmState());
		assertEquals(now, status.getTimestamp());
		assertTrue(status.isObjectDetected());
	}

	@Test /** mpw verofu regiostered observers */
	void testObserverNotification() {
		RobotStatusStore store = new RobotStatusStore();
		List<RobotStatus> received = new ArrayList<>();

		StatusObserver observer = status -> received.add(status);
		store.addObserver(observer);
		store.updateStatus(10.0, 32.0, true, ArmState.OBJECT_DETECTED, SafetyState.WARNING,
				Instant.now());

		assertEquals(1, received.size());
		assertEquals(Double.valueOf(32.0), received.get(0).getTemperature());
	}

	@Test /* Verify that it removes when stoped */
	void testRemoveObserver() {
		RobotStatusStore store = new RobotStatusStore();
		List<RobotStatus> received = new ArrayList<>();
		StatusObserver observer = status -> received.add(status);
		store.addObserver(observer);
		store.removeObserver(observer);
		store.updateStatus(10.0, 20.0, false, ArmState.IDLE, SafetyState.NORMAL, Instant.now());

		assertEquals(0, received.size());
	}

	@Test /** verify && check if modifyin the return copy does */
	void testDefensiveCopy() {
		RobotStatusStore store = new RobotStatusStore();
		RobotStatus copy = store.getStatus();
		copy.updateStatus(99.0, 99.0, true, ArmState.IDLE, SafetyState.NORMAL, Instant.now());

		RobotStatus actual = store.getStatus();

		assertNull(actual.getTemperature());
		assertEquals(ArmState.STOPPED, actual.getArmState());
	}
}
