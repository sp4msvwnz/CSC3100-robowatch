package com.robowatch.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import com.robowatch.dashboard.DashboardPanel;
import com.robowatch.mqtt.MqttSensorMessageHandler;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.pickup.PickupRejection;
import com.robowatch.pickup.PickupSafetyValidator;
import com.robowatch.sensor.SensorReadingStatus;
import com.robowatch.sensor.SensorSnapshot;
import com.robowatch.temperature.SafetyMonitor;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Tests simulated sensor, dashboard, and pickup workflows.
 *
 * @author Omar C
 */
class RobotWorkflowIntegrationTest {
    @Test
    void simulatedReadingsReachDashboardAndSafePickup() throws Exception {
        AtomicReference<DashboardPanel> panel = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> panel.set(new DashboardPanel(new SafetyMonitor(40, (value, threshold) -> value >= threshold))));
        MutableClock clock = new MutableClock();
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();
        MqttSensorMessageHandler messages = new MqttSensorMessageHandler(
                subscriber, error -> { throw error; });
        try (SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, arm,
                new PickupSafetyValidator(40, (value, threshold) -> value >= threshold),
                10, Duration.ofSeconds(10), Duration.ofSeconds(10), clock,
                snapshot -> panel.get().updateStatus(DashboardStatusAdapter.from(snapshot)),
                error -> { throw error; })) {
            subscriber.connectionChanged(true);
            messages.handle(MqttSensorMessageHandler.PROXIMITY_TOPIC, "{\"value\":10}");
            messages.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, "{\"value\":39}");
            assertEquals(PickupRejection.NONE, workflow.requestPickup());
            assertEquals(ArmState.PICKING_UP, arm.getState());
            SwingUtilities.invokeAndWait(() -> {
                assertEquals("Proximity: 10.0", text(panel.get(), 1));
                assertEquals("Temperature: 39.0 C", text(panel.get(), 2));
                assertEquals("Object detected: Yes", text(panel.get(), 3));
                assertEquals("Detection events: 1", text(panel.get(), 4));
            });
            messages.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, "{\"value\":40}");
            assertEquals(ArmState.STOPPED, arm.getState());
            assertEquals(PickupRejection.OVERHEATING, workflow.requestPickup());
            SwingUtilities.invokeAndWait(() -> assertEquals("WARNING: Overheating", text(panel.get(), 5)));
        }
    }

    @Test
    void repeatedSamplesRefreshFreshnessAndDetectionCountsTransitions() {
        MutableClock clock = new MutableClock();
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        try (SimulatedWorkflow workflow = workflow(subscriber, new SimulatedArmController(), clock)) {
            subscriber.connectionChanged(true);
            subscriber.acceptProximity(5);
            subscriber.acceptTemperature(30);
            clock.advance(Duration.ofSeconds(9));
            subscriber.acceptTemperature(30);
            assertThrows(IllegalArgumentException.class, () -> subscriber.acceptProximity(-1));
            clock.advance(Duration.ofSeconds(1));
            SensorSnapshot status = workflow.refresh();
            assertEquals(SensorReadingStatus.STALE, status.proximityStatus());
            assertEquals(SensorReadingStatus.CURRENT, status.temperatureStatus());
            assertEquals(5, status.proximity().value());
            assertEquals(PickupRejection.PROXIMITY_UNAVAILABLE, workflow.requestPickup());
            subscriber.acceptProximity(15);
            assertEquals(PickupRejection.OBJECT_OUT_OF_RANGE, workflow.requestPickup());
            subscriber.acceptProximity(5);
            assertEquals(2, workflow.refresh().detectionCount());
        }
    }

    @Test
    void connectionLossStopsPickupAndReconnectRequiresNewSamples() {
        MutableClock clock = new MutableClock();
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();
        try (SimulatedWorkflow workflow = workflow(subscriber, arm, clock)) {
            subscriber.connectionChanged(true);
            subscriber.acceptProximity(5);
            subscriber.acceptTemperature(30);
            assertEquals(PickupRejection.NONE, workflow.requestPickup());
            subscriber.connectionChanged(false);
            assertEquals(ArmState.STOPPED, arm.getState());
            SensorSnapshot disconnected = workflow.refresh();
            assertFalse(disconnected.connected());
            assertNull(disconnected.proximity());
            subscriber.connectionChanged(true);
            assertEquals(PickupRejection.PROXIMITY_UNAVAILABLE, workflow.requestPickup());
            subscriber.acceptProximity(5);
            assertEquals(PickupRejection.TEMPERATURE_UNAVAILABLE, workflow.requestPickup());
        }
    }

    @Test
    void scheduledCheckStopsActivePickupWhenReadingsBecomeStale() throws Exception {
        MutableClock clock = new MutableClock();
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();
        CountDownLatch stale = new CountDownLatch(1);
        AtomicReference<RuntimeException> failure = new AtomicReference<>();
        try (SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, arm, new PickupSafetyValidator(40),
                10, Duration.ofSeconds(10), Duration.ofMillis(10), clock,
                status -> {
                    if (status.proximityStatus() == SensorReadingStatus.STALE) stale.countDown();
                }, failure::set)) {
            subscriber.connectionChanged(true);
            subscriber.acceptProximity(5);
            subscriber.acceptTemperature(30);
            assertEquals(PickupRejection.NONE, workflow.requestPickup());
            clock.advance(Duration.ofSeconds(10));
            assertTrue(stale.await(2, TimeUnit.SECONDS));
            assertEquals(ArmState.STOPPED, arm.getState());
            assertNull(failure.get());
        }
    }

    @Test
    void failedStopIsReportedAndUnsafeStatusIsStillPublished() {
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        AtomicReference<SensorSnapshot> observed = new AtomicReference<>();
        ArmController failingArm = new ArmController() {
            public ArmState getState() { return ArmState.PICKING_UP; }
            public boolean transitionTo(ArmState next) { return false; }
        };
        try (SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, failingArm, new PickupSafetyValidator(40),
                10, Duration.ofSeconds(10), Duration.ofSeconds(10), new MutableClock(),
                observed::set, error -> { throw error; })) {
            assertThrows(IllegalStateException.class, () -> subscriber.connectionChanged(true));
            assertTrue(observed.get().connected());
            assertEquals(SensorReadingStatus.UNAVAILABLE, observed.get().temperatureStatus());
        }
    }

    @Disabled("Requires the external MCP integration")
    @Test
    void realMcpWorkflow() {
    }

    private static SimulatedWorkflow workflow(MqttSensorSubscriber subscriber, SimulatedArmController arm, Clock clock) {
        return new SimulatedWorkflow(subscriber, arm, new PickupSafetyValidator(40), 10,
                Duration.ofSeconds(10), Duration.ofSeconds(10), clock, status -> { }, error -> { throw error; });
    }

    private static String text(DashboardPanel panel, int index) {
        return ((JLabel) panel.getComponent(index)).getText();
    }

    private static final class MutableClock extends Clock {
        private volatile Instant now = Instant.parse("2026-01-01T00:00:00Z");
        void advance(Duration duration) { now = now.plus(duration); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) {
            if (!ZoneOffset.UTC.equals(zone)) throw new IllegalArgumentException("Only UTC is supported");
            return this;
        }
        @Override public Instant instant() { return now; }
    }


    @Test
    void stoppedArmRejectsOtherwiseSafePickup() {
	    MutableClock clock = new MutableClock();
	    MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
	    SimulatedArmController arm = new SimulatedArmController();

	    try (SimulatedWorkflow workflow = workflow(subscriber, arm, clock)) {
		    subscriber.connectionChanged(true);
		    subscriber.acceptProximity(5);
		    subscriber.acceptTemperature(30);

		    assertTrue(arm.transitionTo(ArmState.STOPPED));
		    assertEquals(PickupRejection.ARM_STOPPED, workflow.requestPickup());
		    assertEquals(ArmState.STOPPED, arm.getState());
	    }
	}

    /** User Story #14 
     * Verifies that new sensor msg refreshes thru dashboard values*/

    @Test
    void newMqttReadingsUpdateDashboardValues() throws Exception {
	    AtomicReference<DashboardPanel> panel = new AtomicReference<>();
	    SwingUtilities.invokeAndWait(() -> panel.set(new DashboardPanel(40)));

	    MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
	    SimulatedArmController arm = new SimulatedArmController();

	    MqttSensorMessageHandler messages = new MqttSensorMessageHandler(
			    subscriber, error -> { throw error; });
	    try (SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, arm,
				    new PickupSafetyValidator(40), 10,
				    Duration.ofSeconds(10),
				    Duration.ofSeconds(10),
				    new MutableClock(),
				    snapshot -> panel.get().updateStatus(
					    DashboardStatusAdapter.from(snapshot)),
				    error -> { throw error; })) {
		    subscriber.connectionChanged(true);
		    assertTrue(subscriber.status().connected());

		    messages.handle(MqttSensorMessageHandler.PROXIMITY_TOPIC, "{\"value\":5}");

		    messages.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, "{\"value\":25}");

		    assertEquals(5.0, subscriber.status().proximity());
		    assertEquals(25.0, subscriber.status().temperatureC());

		    SwingUtilities.invokeAndWait(() -> {
			    assertEquals("Proximity: 5.0", text(panel.get(), 1));
			    assertEquals("Temperature: 25.0 C", text(panel.get(), 2));
			    assertEquals("Object detected: Yes", text(panel.get(), 3));
		    });

		    messages.handle(MqttSensorMessageHandler.PROXIMITY_TOPIC, "{\"value\":15}");
		    messages.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, "{\"value\":30}");

		    SwingUtilities.invokeAndWait(() -> {
			    assertEquals("Proximity: 15.0", text(panel.get(), 1));
			    assertEquals("Temperature: 30.0 C", text(panel.get(), 2));
			    assertEquals("Object detected: No", text(panel.get(), 3));
		    });
		}
    }
	

}
