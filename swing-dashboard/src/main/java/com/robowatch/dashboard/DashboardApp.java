package com.robowatch.dashboard;

import com.robowatch.arm.ArmState;
import com.robowatch.integration.DashboardStatusAdapter;
import com.robowatch.integration.SimulatedArmController;
import com.robowatch.integration.SimulatedWorkflow;
import com.robowatch.mqtt.MqttSensorBrokerClient;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.pickup.PickupSafetyValidator;
import com.robowatch.temperature.SafetyMonitor;
import com.robowatch.temperature.ThresholdAlertStrategy;
import com.robowatch.common.RobotStatusStore;
import com.robowatch.integration.SensorStatusBridge;
import com.robowatch.temperature.TemperatureSafetyDecision;
import com.robowatch.temperature.TemperatureSafetyLimits;
import com.robowatch.arm.ArmController;
import com.robowatch.arm.PublishingArmController;
import com.robowatch.mqtt.MqttArmStatePublisher;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.JButton;
import com.robowatch.pickup.PickupRejection;

/**
 * Starts the MQTT-connected Swing dashboard.
 *
 * @author Omar C
 */
public final class DashboardApp {
    private static final String DEFAULT_BROKER_URI = "tcp://localhost:1883";
    private static final double DEFAULT_PICKUP_RANGE = 10;
    private static final long DEFAULT_STALE_AFTER_SECONDS = 10;

    private DashboardApp() {
    }

    public static void main(String[] args) {
        if (args.length < 1 || args.length > 4) {
            throw new IllegalArgumentException(
                    "Provide temperature threshold (C) and optional broker URI, pickup range, and stale-after seconds");
        }
        double thresholdC = Double.parseDouble(args[0]);
        String brokerUri = args.length > 1 ? args[1] : DEFAULT_BROKER_URI;
        double pickupRange = args.length > 2 ? Double.parseDouble(args[2]) : DEFAULT_PICKUP_RANGE;
        long staleAfterSeconds = args.length > 3
                ? Long.parseLong(args[3]) : DEFAULT_STALE_AFTER_SECONDS;
        if (!Double.isFinite(thresholdC) || !Double.isFinite(pickupRange) || pickupRange < 0
                || staleAfterSeconds < 1 || brokerUri.isBlank()) {
            throw new IllegalArgumentException(
                    "Threshold and pickup range must be finite, range nonnegative, stale-after positive, and broker URI nonempty");
        }
        SwingUtilities.invokeLater(() ->
                show(thresholdC, brokerUri, pickupRange, Duration.ofSeconds(staleAfterSeconds)));
    }

    private static void show(double thresholdC, String brokerUri, double pickupRange, Duration staleAfter) {
	ThresholdAlertStrategy alertStrategy = new ThresholdAlertStrategy();
	double warningC = Double.parseDouble(
			System.getProperty("robotwatch.warningC", Double.toString(thresholdC -2.0)));
	TemperatureSafetyDecision safetyDecision = new TemperatureSafetyDecision(
			new TemperatureSafetyLimits(warningC, thresholdC));
	DashboardPanel dashboard = new DashboardPanel(new SafetyMonitor(thresholdC, alertStrategy),
			safetyDecision);

        JLabel feedback = new JLabel("Connecting to " + brokerUri);
        JLabel armState = new JLabel("Arm: " + ArmState.IDLE);
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        SimulatedArmController arm = new SimulatedArmController();

	AtomicReference<MqttArmStatePublisher> statePublisher = new AtomicReference<>();
	ArmController publishingArm = new PublishingArmController(arm, state -> {
            	MqttArmStatePublisher publisher = statePublisher.get();

            	if (publisher != null) {
                	try {
                    	publisher.publish(state);
                	} catch (org.eclipse.paho.client.mqttv3.MqttException error) {
                   	 reportError(feedback, new IllegalStateException(
                                    	"Unable to publish arm state", error));
                	}
           	 }
        },
        error -> reportError(feedback, error));
        SimulatedWorkflow workflow = new SimulatedWorkflow(subscriber, publishingArm,
                new PickupSafetyValidator(thresholdC, alertStrategy), pickupRange,
                staleAfter, Duration.ofMillis(250), Clock.systemUTC(),
                snapshot -> SwingUtilities.invokeLater(() -> {
                    dashboard.updateStatus(DashboardStatusAdapter.from(snapshot));
                    armState.setText("Arm: " + arm.getState());
                    feedback.setText(snapshot.connected()
                            ? "Connected to MQTT broker"
                            : "Disconnected from MQTT broker");
                }),
                error -> reportError(feedback, error));

	RobotStatusStore statusStore = new RobotStatusStore();
	SensorStatusBridge statusBridge = new SensorStatusBridge(
			subscriber,
			statusStore,
			arm,
			safetyDecision,
			pickupRange,
			Clock.systemUTC());
	statusStore.addObserver(status -> SwingUtilities.invokeLater(() 
				-> armState.setText("Arm: " + status.getArmState())));

        AtomicReference<MqttSensorBrokerClient> brokerReference = new AtomicReference<>();
        JFrame frame = new JFrame("RoboWatch - MQTT dashboard");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
		statusBridge.close();
                workflow.close();
		MqttArmStatePublisher publisher = statePublisher.getAndSet(null);
		if (publisher != null) {
    			try {
        			publisher.close();
    			} catch (org.eclipse.paho.client.mqttv3.MqttException error) {
        			reportError(feedback, new IllegalStateException(
                        	"Unable to close arm-state publisher", error));
    			}
		}

                MqttSensorBrokerClient broker = brokerReference.get();
                if (broker != null) {
                    broker.close();
                }
            }
        });
        JPanel content = new JPanel(new BorderLayout());
        content.add(dashboard, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
	JButton pickupButton = new JButton("Request Pickup");
	pickupButton.addActionListener(event -> {
		try {
			PickupRejection result = workflow.requestPickup();
			feedback.setText(result == PickupRejection.NONE
					? "Simulated pickup started"
					: "Pickup rejected: " + result);
			armState.setText("Arm: " + arm.getState());
		} catch (RuntimeException error) {
			reportError(feedback, error);
		}
	});
	footer.add(pickupButton, BorderLayout.EAST);
        footer.add(armState, BorderLayout.WEST);
        footer.add(feedback, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        frame.add(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
	try {
		statePublisher.set(new MqttArmStatePublisher(brokerUri));
	} catch (org.eclipse.paho.client.mqttv3.MqttException error) {
		reportError(feedback, new IllegalStateException(
					"Unable to connect arm-state publisher", error));
	}

        try {
            MqttSensorBrokerClient broker = new MqttSensorBrokerClient(
                    brokerUri, subscriber, error -> reportError(feedback, error));
            brokerReference.set(broker);
            broker.connect();
        } catch (org.eclipse.paho.client.mqttv3.MqttException | IllegalArgumentException error) {
            reportError(feedback, new IllegalStateException("Unable to start MQTT client", error));
        }
    }

    private static void reportError(JLabel feedback, RuntimeException error) {
        System.err.println(error.getMessage());
        SwingUtilities.invokeLater(() -> feedback.setText("MQTT error: " + error.getMessage()));
    }
}
