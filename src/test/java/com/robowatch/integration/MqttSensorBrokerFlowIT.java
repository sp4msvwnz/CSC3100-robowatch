package com.robowatch.integration;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.robowatch.dashboard.DashboardPanel;
import com.robowatch.dashboard.DashboardStatus;
import com.robowatch.mqtt.MqttSensorBrokerClient;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.pickup.PickupSafetyValidator;
import com.robowatch.temperature.SafetyMonitor;
import com.robowatch.temperature.ThresholdAlertStrategy;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/**
 * Tests the Docker MQTT simulator's data path to the dashboard.
 *
 * @author Omar C
 */
class MqttSensorBrokerFlowIT {
    @Test
    void dockerSimulatorMessagesReachSwingDashboard() throws Exception {
        String brokerUri = System.getProperty("robowatch.mqtt.brokerUri", "tcp://localhost:1883");
        AtomicReference<DashboardPanel> panel = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> panel.set(new DashboardPanel(
                new SafetyMonitor(40, new ThresholdAlertStrategy()))));
        CountDownLatch connected = new CountDownLatch(1);
        CountDownLatch dashboardShowsSimulatorData = new CountDownLatch(1);
        AtomicReference<RuntimeException> failure = new AtomicReference<>();
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();
        try (SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, arm,
                     new PickupSafetyValidator(40), 10,
                     Duration.ofSeconds(10), Duration.ofMillis(100), Clock.systemUTC(),
                     snapshot -> render(panel.get(), snapshot, connected, dashboardShowsSimulatorData),
                     failure::set);
             MqttSensorBrokerClient broker = new MqttSensorBrokerClient(
                     brokerUri, subscriber, failure::set)) {
            broker.connect();

            assertTrue(connected.await(5, TimeUnit.SECONDS), "Dashboard did not connect to the broker");
            assertTrue(dashboardShowsSimulatorData.await(20, TimeUnit.SECONDS),
                    "Dashboard did not show the simulator's detected, overheating state");

	    /* story #9: verify the publisher timestamp */
	    assertNotNull(subscriber.status().temperaturePublishedAt(),
			    "Temperature publisher timestamop was not preserved");

            assertNull(failure.get(), "MQTT integration reported an error");
        }
    }

    private static void render(DashboardPanel panel, com.robowatch.sensor.SensorSnapshot snapshot,
                               CountDownLatch connected, CountDownLatch dashboardShowsSimulatorData) {
        DashboardStatus status = DashboardStatusAdapter.from(snapshot);
        panel.updateStatus(status);
        if (status.connected()) {
            connected.countDown();
        }
        if (status.connected() && status.proximityState() == DashboardStatus.ReadingState.CURRENT
                && status.temperatureState() == DashboardStatus.ReadingState.CURRENT
                && Boolean.TRUE.equals(status.objectDetected()) && status.detectionCount() >= 2
                && status.temperatureC() > 40) {
            SwingUtilities.invokeLater(() -> {
                if (text(panel, 1).equals("Proximity: 5.0")
                        && text(panel, 2).equals("Temperature: 41.0 C")
                        && text(panel, 3).equals("Object detected: Yes")
                        && text(panel, 4).equals("Detection events: " + status.detectionCount())
                        && text(panel, 5).equals("WARNING: Overheating")) {
                    dashboardShowsSimulatorData.countDown();
                }
            });
        }
    }

    private static String text(DashboardPanel panel, int index) {
        return ((JLabel) panel.getComponent(index)).getText();
    }
}
