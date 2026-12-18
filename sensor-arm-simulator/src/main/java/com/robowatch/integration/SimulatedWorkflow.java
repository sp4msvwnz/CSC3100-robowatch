package com.robowatch.integration;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.mqtt.RobotStatus;
import com.robowatch.pickup.PickupRejection;
import com.robowatch.pickup.PickupSafetyMonitor;
import com.robowatch.pickup.PickupSafetyValidator;

import com.robowatch.sensor.ProximityMessageBuilder; /* Story #8 - changes - adding proximity/temp */
import com.robowatch.sensor.TemperatureMessageBuilder;

import com.robowatch.sensor.SensorReading;
import com.robowatch.sensor.SensorReadingStatus;
import com.robowatch.sensor.SensorSnapshot;
import com.robowatch.sensor.SensorStatusTracker;
import java.beans.PropertyChangeListener;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Coordinates simulated input only. This is not a real-time or hardware safety controller.
 *
 * @author Omar C
 */
public final class SimulatedWorkflow implements AutoCloseable {
    private final MqttSensorSubscriber subscriber;
    private final ArmController arm;
    private final PickupSafetyValidator validator;
    private final PickupSafetyMonitor monitor;
    private final SensorStatusTracker proximity;
    private final SensorStatusTracker temperature;
    private final double pickupRange;
    private final Clock clock;
    private final Consumer<SensorSnapshot> observer;
    private final Consumer<RuntimeException> errorHandler;
    private final ScheduledExecutorService scheduler;
    private final PropertyChangeListener listener = event ->
            onStatus((RobotStatus) event.getOldValue(), (RobotStatus) event.getNewValue());
    private boolean connected;
    private boolean closed;
    private Boolean lastDetection;
    private long detectionCount;
    private SensorSnapshot snapshot;

    public SimulatedWorkflow(MqttSensorSubscriber subscriber, ArmController arm,
                             PickupSafetyValidator validator, double pickupRange,
                             Duration staleAfter, Duration checkInterval, Clock clock,
                             Consumer<SensorSnapshot> observer, Consumer<RuntimeException> errorHandler) {
        this.subscriber = Objects.requireNonNull(subscriber, "subscriber");
        this.arm = Objects.requireNonNull(arm, "arm");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.monitor = new PickupSafetyMonitor(arm, validator);
        this.clock = Objects.requireNonNull(clock, "clock");
        this.observer = Objects.requireNonNull(observer, "observer");
        this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler");
        if (!Double.isFinite(pickupRange) || pickupRange < 0) {
            throw new IllegalArgumentException("Pickup range must be finite and nonnegative");
        }
        this.pickupRange = pickupRange;
        this.proximity = new SensorStatusTracker(staleAfter);
        this.temperature = new SensorStatusTracker(staleAfter);
        Objects.requireNonNull(checkInterval, "checkInterval");
        if (checkInterval.compareTo(Duration.ofMillis(1)) < 0 || checkInterval.compareTo(staleAfter) > 0) {
            throw new IllegalArgumentException("Check interval must be at least 1 ms and at most the staleness interval");
        }
        long intervalMillis = checkInterval.toMillis();
        if (!subscriber.status().equals(RobotStatus.unavailable())) {
            throw new IllegalArgumentException("Workflow requires a new, disconnected subscriber");
        }
        snapshot = new SensorSnapshot(null, SensorReadingStatus.UNAVAILABLE,
                null, SensorReadingStatus.UNAVAILABLE, false, null, 0);
        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "simulated-safety-check");
            thread.setDaemon(true);
            return thread;
        });
        subscriber.addStatusListener(listener);
        scheduler.scheduleAtFixedRate(this::scheduledRefresh, intervalMillis, intervalMillis, TimeUnit.MILLISECONDS);
    }

    private synchronized void onStatus(RobotStatus previous, RobotStatus next) {
        if (closed) {
            return;
        }
        connected = next.connected();
        if (!connected) {
            proximity.clear();
            temperature.clear();
        } else {
            Instant now = clock.instant();
	    /* Story #8 - Adding SensorDataValidator */

            if (next.proximityRevision() != previous.proximityRevision()) {
                proximity.accept(ProximityMessageBuilder.build(next.proximity(), now));
            }
            if (next.temperatureRevision() != previous.temperatureRevision()) {
                temperature.accept(TemperatureMessageBuilder.build(next.temperatureC(), now));
            }
        }
        refresh();
    }

    public synchronized SensorSnapshot refresh() {
        if (closed) {
            throw new IllegalStateException("Workflow is closed");
        }
        Instant now = clock.instant();
        SensorReadingStatus proximityStatus = proximity.status(now, connected);
        SensorReadingStatus temperatureStatus = temperature.status(now, connected);
        SensorReading proximityReading = proximity.lastReading();
        SensorReading temperatureReading = temperature.lastReading();
        Boolean detected = proximityStatus == SensorReadingStatus.CURRENT
                ? proximityReading.value() <= pickupRange : null;
        if (Boolean.TRUE.equals(detected) && !Boolean.TRUE.equals(lastDetection)) {
            detectionCount = Math.incrementExact(detectionCount);
        }
        lastDetection = detected;
        SensorSnapshot next = new SensorSnapshot(proximityReading, proximityStatus,
                temperatureReading, temperatureStatus, connected, detected, detectionCount);
        boolean changed = !next.equals(snapshot);
        snapshot = next;
        try {
            monitor.check(detected, proximityStatus == SensorReadingStatus.CURRENT,
                    temperatureReading == null ? null : temperatureReading.value(),
                    temperatureStatus == SensorReadingStatus.CURRENT);
        } finally {
            if (changed) {
                observer.accept(next);
            }
        }
        return snapshot;
    }

    public synchronized PickupRejection requestPickup() {
        SensorSnapshot current = refresh();
        PickupRejection result = validator.evaluate(current.objectDetected(),
                current.proximityStatus() == SensorReadingStatus.CURRENT,
                current.temperature() == null ? null : current.temperature().value(),
                current.temperatureStatus() == SensorReadingStatus.CURRENT);
        if (result != PickupRejection.NONE) {
            return result;
        }
	if (arm.getState() == ArmState.STOPPED) {
		return PickupRejection.ARM_STOPPED;
	}
        if (arm.getState() == ArmState.IDLE && !arm.transitionTo(ArmState.OBJECT_DETECTED)) {
            throw new IllegalStateException("Could not enter the object-detected state");
        }
        if (arm.getState() != ArmState.OBJECT_DETECTED || !arm.transitionTo(ArmState.PICKING_UP)) {
            throw new IllegalStateException("Arm is not ready to start pickup");
        }
        return PickupRejection.NONE;
    }

    private void scheduledRefresh() {
        try {
            synchronized (this) {
                if (!closed) {
                    refresh();
                }
            }
        } catch (RuntimeException error) {
            errorHandler.accept(error);
        }
    }

    @Override
    public void close() {
        synchronized (this) {
            closed = true;
        }
        subscriber.removeStatusListener(listener);
        scheduler.shutdownNow();
    }
}
