
package com.robowatch.integration;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import com.robowatch.common.RobotStatusStore;
import com.robowatch.common.SafetyState;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.temperature.TemperatureSafetyDecision;

import java.beans.PropertyChangeListener;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

/**
 * Connects MQTT sensor updates to the shared robot status.
 * @Author: Diego MArtinez PArra
 * Version: 1.0
 * Story #11 - Tasks #40 and #41.
 */

public final class SensorStatusBridge implements AutoCloseable {

	private final MqttSensorSubscriber subscriber;
    	private final RobotStatusStore store;
    	private final ArmController arm;
    	private final TemperatureSafetyDecision decision;
    	private final double detectionRange;
    	private final Clock clock;

    	private boolean closed;

    	private final PropertyChangeListener listener = event ->
           	 onStatus(
                    	(com.robowatch.mqtt.RobotStatus) event.getOldValue(),
                    	(com.robowatch.mqtt.RobotStatus) event.getNewValue()
           	 );

    	public SensorStatusBridge(
            	MqttSensorSubscriber subscriber,
            	RobotStatusStore store,
            	ArmController arm,
            	TemperatureSafetyDecision decision,
            	double detectionRange,
            	Clock clock) {

        	this.subscriber = Objects.requireNonNull(subscriber);
        	this.store = Objects.requireNonNull(store);
        	this.arm = Objects.requireNonNull(arm);
        	this.decision = Objects.requireNonNull(decision);
        	this.clock = Objects.requireNonNull(clock);

        	if (!Double.isFinite(detectionRange) || detectionRange < 0) {
            	throw new IllegalArgumentException(
                    	"Detection range must be finite and nonnegative");
        	}

        	this.detectionRange = detectionRange;

        	subscriber.addStatusListener(listener);
    	}

    	private synchronized void onStatus(
            	com.robowatch.mqtt.RobotStatus previous,
            	com.robowatch.mqtt.RobotStatus next) {

        	if (closed) {
            	return;
        	}

        	boolean proximityChanged =
                	previous.proximityRevision() != next.proximityRevision();

        	boolean temperatureChanged =
                	previous.temperatureRevision() != next.temperatureRevision();

        	boolean connectionChanged =
                	previous.connected() != next.connected();

        	if (!proximityChanged && !temperatureChanged && !connectionChanged) {
            	return;
        	}

        	Double distance = next.connected() ? next.proximity() : null;

        	Double temperature = next.connected() ? next.temperatureC() : null;

        	boolean detected = distance != null && distance <= detectionRange;

        	if (detected && arm.getState() == ArmState.IDLE) {
            	transitionTo(ArmState.OBJECT_DETECTED);
        	} else if (!detected  && arm.getState() == ArmState.OBJECT_DETECTED) {
            	transitionTo(ArmState.IDLE);
        	}

        	SafetyState safety = temperature == null ? SafetyState.WARNING
                	: decision.evaluateAndApply(temperature, arm);

        	Instant timestamp = clock.instant();

        	if (temperatureChanged && temperature != null && next.temperaturePublishedAt() != null) {
            	timestamp = next.temperaturePublishedAt();
        	}

        	Instant previousTimestamp = store.getStatus().getTimestamp();

        	if (previousTimestamp != null && previousTimestamp.isAfter(timestamp)) {
            	timestamp = previousTimestamp;
        	}

        	store.updateStatus(
                	distance,
                	temperature,
                	detected,
                	arm.getState(),
                	safety,
                	timestamp
        	);
    	}

    	private void transitionTo(ArmState next) {
        	if (!arm.transitionTo(next)) {
            	throw new IllegalStateException(
                    	"Could not transition arm to " + next);
        	}
    	}

    	@Override
    	public synchronized void close() {
        	if (!closed) {
            	closed = true;
            	subscriber.removeStatusListener(listener);
        	}
    	}
}

