
package com.robowatch.integration;

import com.robowatch.arm.ArmState;
import com.robowatch.common.RobotStatus;
import com.robowatch.common.RobotStatusStore;
import com.robowatch.common.SafetyState;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.temperature.TemperatureSafetyDecision;
import com.robowatch.temperature.TemperatureSafetyLimits;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SensorStatusBridgeTest {

	private final MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

    	private final RobotStatusStore store = new RobotStatusStore();

    	private final SimulatedArmController arm = new SimulatedArmController();

    	private final TemperatureSafetyDecision decision = new TemperatureSafetyDecision(
			new TemperatureSafetyLimits(38.0, 40.0));

    	private final Clock clock = Clock.fixed(Instant.parse("2026-12-17T11:00:00Z"), ZoneOffset.UTC);

    	private SensorStatusBridge createBridge() {
        	return new SensorStatusBridge(subscriber, store, arm, decision, 10.0, clock);
    	}

    	@Test
    	void proximityUpdatesSharedStatusAndNotifiesObserver() {
        	List<RobotStatus> received = new ArrayList<>();
        	store.addObserver(received::add);

        	try (SensorStatusBridge bridge = createBridge()) {
            	subscriber.connectionChanged(true);

            	int before = received.size();

            	subscriber.acceptProximity(5.0);

            	assertEquals(5.0, store.getStatus().getDistance());
            	assertTrue(store.getStatus().isObjectDetected());
            	assertEquals(ArmState.OBJECT_DETECTED,
                    store.getStatus().getArmState());
            	assertEquals(before + 1, received.size());

            	subscriber.acceptProximity(15.0);

            	assertFalse(store.getStatus().isObjectDetected());
            	assertEquals(ArmState.IDLE, arm.getState());
        	}
    	}

    	@Test
    	void temperatureUpdatesSafetyAndStopsArm() {
        	try (SensorStatusBridge bridge = createBridge()) {
            	subscriber.connectionChanged(true);

            	subscriber.acceptTemperature(39.0);

            	assertEquals(SafetyState.WARNING, store.getStatus().getSafetyState());

            	Instant publishedAt = Instant.parse("2026-12-17T12:00:00Z");

            	subscriber.acceptTemperature(41.0, publishedAt);

            	assertEquals(41.0, store.getStatus().getTemperature());

            	assertEquals(SafetyState.STOPPED, store.getStatus().getSafetyState());

            	assertEquals(ArmState.STOPPED, arm.getState());
            	assertEquals(publishedAt, store.getStatus().getTimestamp());
        	}
    	}

    	@Test
    	void normalTemperatureUpdatesSafetyStatus() {
        	try (SensorStatusBridge bridge = createBridge()) {
            	subscriber.connectionChanged(true);
            	subscriber.acceptTemperature(25.0);

            	assertEquals(SafetyState.NORMAL, store.getStatus().getSafetyState());

            	assertEquals(ArmState.IDLE, arm.getState());
        	}
    	}

    	@Test
    	void disconnectClearsCurrentSensorInformation() {
        	try (SensorStatusBridge bridge = createBridge()) {
            	subscriber.connectionChanged(true);
            	subscriber.acceptProximity(5.0);

            	subscriber.connectionChanged(false);

            	assertNull(store.getStatus().getDistance());
            	assertNull(store.getStatus().getTemperature());
            	assertFalse(store.getStatus().isObjectDetected());
            	assertEquals(SafetyState.WARNING, store.getStatus().getSafetyState());
        	}
    	}


	/**
 	* Sprint 1 - Task #24
 	* Verifies the exact pickup-zone boundary.
 	*/
	@Test
	void detectsObjectExactlyAtPickupZoneBoundary() {

    		try (SensorStatusBridge bridge = createBridge()) {

        		subscriber.connectionChanged(true);

        		// Pickup-zone limit = 10.0
        		subscriber.acceptProximity(10.0);

        		assertEquals(10.0, store.getStatus().getDistance());

        		assertTrue(store.getStatus().isObjectDetected());

        		assertEquals(ArmState.OBJECT_DETECTED, store.getStatus().getArmState());

        		// Outside the boundary.
        		subscriber.acceptProximity(10.1);

        		assertFalse(store.getStatus().isObjectDetected());

        		assertEquals(ArmState.IDLE, arm.getState());
    		}
	}

}

