package com.robowatch.integration;

import com.robowatch.arm.ArmState;
import com.robowatch.dashboard.DashboardPanel;
import com.robowatch.mqtt.MqttSensorBrokerClient;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.mqtt.MqttTemperaturePublisher;
import com.robowatch.pickup.PickupSafetyValidator;
import com.robowatch.temperature.SafetyMonitor;
import com.robowatch.temperature.ThresholdAlertStrategy;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that an MQTT temperature reading stops the simulated arm
 * and displays an overheating warning.
 */
class OverheatingWorkflowIT {

    @Test
    void overheatingStopsArmAndUpdatesDashboard() throws Exception {
        String brokerUri = "tcp://localhost:1883";
        double thresholdC = 75.0;

        AtomicReference<DashboardPanel> panel = new AtomicReference<>();
        AtomicReference<RuntimeException> failure = new AtomicReference<>();

        // Swing components must be created on the Swing event thread.
        SwingUtilities.invokeAndWait(() -> panel.set(new DashboardPanel(
                new SafetyMonitor(thresholdC, new ThresholdAlertStrategy())
        )));

        CountDownLatch connected = new CountDownLatch(1);
        CountDownLatch warningAndStopObserved = new CountDownLatch(1);

        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();

        try (SimulatedWorkflow workflow = new SimulatedWorkflow(
                    subscriber,
                    arm,
                    new PickupSafetyValidator(thresholdC),
                    10,
                    Duration.ofSeconds(10),
                    Duration.ofMillis(100),
                    Clock.systemUTC(),
                    snapshot -> {
                        // Update and inspect the dashboard on the Swing thread.
                        SwingUtilities.invokeLater(() -> {
                            var status = DashboardStatusAdapter.from(snapshot);
                            panel.get().updateStatus(status);

                            if (status.connected()) {
                                connected.countDown();
                            }

                            JLabel warning = (JLabel) panel.get().getComponent(5);
                            if (arm.getState() == ArmState.STOPPED
                                    && warning.getText().equals("WARNING: Overheating")) {
                                warningAndStopObserved.countDown();
                            }
                        });
                    },
                    failure::set);
             MqttSensorBrokerClient broker =
                    new MqttSensorBrokerClient(brokerUri, subscriber, failure::set)) {

            broker.connect();
            assertTrue(connected.await(5, TimeUnit.SECONDS),
                    "Dashboard did not connect to the broker");

            // Publish while the asynchronous subscriber finishes subscribing.
           // Wait for an 85°C reading from the Docker simulator container.
            assertTrue(warningAndStopObserved.await(60, TimeUnit.SECONDS),
                     "The arm did not stop or the dashboard did not show the warning");
            assertNull(failure.get(), "The workflow reported an error");
        }
    }
}
