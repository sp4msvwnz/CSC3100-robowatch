package com.robowatch.integration;

import com.robowatch.arm.ArmState;
import com.robowatch.dashboard.DashboardPanel;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.pickup.PickupRejection;
import com.robowatch.pickup.PickupSafetyValidator;
import com.robowatch.temperature.SafetyMonitor;
import com.robowatch.temperature.TemperatureAlertStrategy;
import com.robowatch.temperature.ThresholdAlertStrategy;
import com.robowatch.common.RobotStatusStore;
import com.robowatch.temperature.TemperatureSafetyDecision;
import com.robowatch.temperature.TemperatureSafetyLimits;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Clock;
import java.time.Duration;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Runs a manual workflow simulation without physical sensors.
 *
 * @author Omar C
 */
public final class SimulatedWorkflowApp {
    private SimulatedWorkflowApp() {
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            throw new IllegalArgumentException("Provide temperature threshold (C), pickup range, and stale-after seconds");
        }
        double threshold = Double.parseDouble(args[0]);
        double range = Double.parseDouble(args[1]);
        long staleSeconds = Long.parseLong(args[2]);
        if (!Double.isFinite(threshold) || !Double.isFinite(range) || range < 0 || staleSeconds < 1) {
            throw new IllegalArgumentException("Threshold and nonnegative range must be finite; stale-after must be at least one second");
        }
        SwingUtilities.invokeLater(() -> show(threshold, range, staleSeconds));
    }

    private static void show(double threshold, double range, long staleSeconds) {
        TemperatureAlertStrategy strategy = new ThresholdAlertStrategy();
        DashboardPanel dashboard = new DashboardPanel(new SafetyMonitor(threshold, strategy));
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();
        JLabel feedback = new JLabel("Simulation only. Connect and enter readings.");
        JLabel armState = new JLabel("Arm: " + arm.getState());
        SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, arm,
                new PickupSafetyValidator(threshold, strategy), range,
                Duration.ofSeconds(staleSeconds), Duration.ofMillis(250), Clock.systemUTC(),
                snapshot -> SwingUtilities.invokeLater(() -> {
                    dashboard.updateStatus(DashboardStatusAdapter.from(snapshot));
                    armState.setText("Arm: " + arm.getState());
                }),
                error -> SwingUtilities.invokeLater(() -> feedback.setText("Safety check error: " + error.getMessage())));
	
        // Story #11 - Synchronize simulated sensor readings.
        RobotStatusStore statusStore = new RobotStatusStore();

        double warningC = Double.parseDouble(
                System.getProperty(
                        "robowatch.warningC",
                        Double.toString(threshold - 2.0)));

        TemperatureSafetyDecision safetyDecision =
                new TemperatureSafetyDecision(
                        new TemperatureSafetyLimits(warningC, threshold));

        SensorStatusBridge statusBridge = new SensorStatusBridge(
                subscriber,
                statusStore,
                arm,
                safetyDecision,
                range,
                Clock.systemUTC());

        statusStore.addObserver(status ->
                SwingUtilities.invokeLater(() ->
                        armState.setText("Arm: " + status.getArmState())));

        JFrame frame = new JFrame("RoboWatch - simulation only");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
		statusBridge.close();
                workflow.close();
            }
        });
        JPanel controls = new JPanel(new GridLayout(0, 2));
        JTextField proximity = new JTextField();
        JTextField temperature = new JTextField();
        JButton connect = new JButton("Connect simulation");
        JButton disconnect = new JButton("Disconnect simulation");
        JButton sendProximity = new JButton("Send proximity");
        JButton sendTemperature = new JButton("Send temperature");
        JButton pickup = new JButton("Request simulated pickup");
        JButton reset = new JButton("Reset stopped arm");
        controls.add(connect);
        controls.add(disconnect);
        controls.add(new JLabel("Proximity (pickup range: " + range + ")"));
        controls.add(proximity);
        controls.add(sendProximity);
        controls.add(new JLabel());
        controls.add(new JLabel("Temperature C (threshold: " + threshold + ")"));
        controls.add(temperature);
        controls.add(sendTemperature);
        controls.add(new JLabel());
        controls.add(pickup);
        controls.add(reset);
        controls.add(armState);
        controls.add(feedback);

        connect.addActionListener(event -> run(feedback, () -> subscriber.connectionChanged(true)));
        disconnect.addActionListener(event -> run(feedback, () -> subscriber.connectionChanged(false)));
        sendProximity.addActionListener(event -> run(feedback, () -> {
            requireConnection(subscriber);
            subscriber.acceptProximity(Double.parseDouble(proximity.getText().trim()));
        }));
        sendTemperature.addActionListener(event -> run(feedback, () -> {
            requireConnection(subscriber);
            subscriber.acceptTemperature(Double.parseDouble(temperature.getText().trim()));
        }));
        pickup.addActionListener(event -> {
            try {
                PickupRejection result = workflow.requestPickup();
                feedback.setText(result == PickupRejection.NONE ? "Simulated pickup started" : "Pickup rejected: " + result);
                armState.setText("Arm: " + arm.getState());
            } catch (IllegalArgumentException | IllegalStateException error) {
                feedback.setText("Error: " + error.getMessage());
            }
        });
        reset.addActionListener(event -> run(feedback, () -> {
            if (arm.getState() != ArmState.STOPPED || !arm.transitionTo(ArmState.IDLE)) {
                throw new IllegalStateException("Only a stopped arm can be reset");
            }
            armState.setText("Arm: " + arm.getState());
        }));
        frame.add(dashboard, BorderLayout.NORTH);
        frame.add(controls, BorderLayout.CENTER);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void requireConnection(MqttSensorSubscriber subscriber) {
        if (!subscriber.status().connected()) {
            throw new IllegalStateException("Connect the simulation first");
        }
    }

    private static void run(JLabel feedback, Runnable action) {
        try {
            action.run();
            feedback.setText("Simulation updated");
        } catch (IllegalArgumentException | IllegalStateException error) {
            feedback.setText("Error: " + error.getMessage());
        }
    }
}
