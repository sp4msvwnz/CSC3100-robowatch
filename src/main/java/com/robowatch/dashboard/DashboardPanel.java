package com.robowatch.dashboard;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class DashboardPanel extends JPanel {
    private final double temperatureThresholdC;
    private final JLabel proximityValue = valueLabel("proximityValue");
    private final JLabel temperatureValue = valueLabel("temperatureValue");
    private final JLabel objectValue = valueLabel("objectValue");
    private final JLabel detectionCountValue = valueLabel("detectionCountValue");
    private final JLabel connectionValue = valueLabel("connectionValue");
    private final JLabel safetyValue = valueLabel("safetyValue");

    public DashboardPanel(double temperatureThresholdC) {
        if (!Double.isFinite(temperatureThresholdC)) {
            throw new IllegalArgumentException("temperatureThresholdC must be finite");
        }
        this.temperatureThresholdC = temperatureThresholdC;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JLabel title = new JLabel("RoboWatch Operator Dashboard", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        add(title, BorderLayout.NORTH);

        JPanel readings = new JPanel(new GridLayout(0, 2, 12, 12));
        addReading(readings, "Proximity", proximityValue);
        addReading(readings, "Temperature", temperatureValue);
        addReading(readings, "Object status", objectValue);
        addReading(readings, "Detection count", detectionCountValue);
        addReading(readings, "MQTT connection", connectionValue);
        addReading(readings, "Safety", safetyValue);
        add(readings, BorderLayout.CENTER);

        updateStatus(DashboardStatus.unavailable());
    }

    public void updateStatus(DashboardStatus status) {
        Objects.requireNonNull(status, "status");
        Runnable update = () -> render(status);
        if (SwingUtilities.isEventDispatchThread()) {
            update.run();
        } else {
            SwingUtilities.invokeLater(update);
        }
    }

    private void render(DashboardStatus status) {
        proximityValue.setText(status.proximityCm()
                .isPresent() ? format(status.proximityCm().getAsDouble()) + " cm" : "Unavailable");
        temperatureValue.setText(status.temperatureC()
                .isPresent() ? format(status.temperatureC().getAsDouble()) + " °C" : "Unavailable");
        objectValue.setText(status.objectDetected() ? "Object detected" : "No object detected");
        detectionCountValue.setText(Long.toString(status.detectionCount()));
        connectionValue.setText(status.mqttConnected() ? "Connected" : "Connection lost");

        if (status.temperatureC().isEmpty()) {
            safetyValue.setText("Temperature unavailable");
        } else if (status.temperatureC().getAsDouble() > temperatureThresholdC) {
            safetyValue.setText("OVERHEATING");
        } else {
            safetyValue.setText("Temperature safe");
        }
    }

    private static void addReading(JPanel panel, String name, JLabel value) {
        JLabel label = new JLabel(name);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label);
        panel.add(value);
    }

    private static JLabel valueLabel(String name) {
        JLabel label = new JLabel("Unavailable");
        label.setName(name);
        return label;
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
