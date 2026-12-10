package com.robowatch.dashboard;

import java.awt.GridLayout;
import java.util.Objects;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class DashboardPanel extends JPanel {
    private final JLabel connection = new JLabel();
    private final JLabel proximity = new JLabel();
    private final JLabel temperature = new JLabel();
    private final JLabel detection = new JLabel();
    private final JLabel count = new JLabel();
    private final JLabel warning = new JLabel();
    private final double temperatureThresholdC;

    public DashboardPanel(double temperatureThresholdC) {
        if (!Double.isFinite(temperatureThresholdC)) {
            throw new IllegalArgumentException("Temperature threshold must be finite");
        }
        this.temperatureThresholdC = temperatureThresholdC;
        setLayout(new GridLayout(0, 1));
        add(connection);
        add(proximity);
        add(temperature);
        add(detection);
        add(count);
        add(warning);
        showStatus(DashboardStatus.unavailable());
    }

    public void updateStatus(DashboardStatus status) {
        Objects.requireNonNull(status, "status");
        if (SwingUtilities.isEventDispatchThread()) {
            showStatus(status);
        } else {
            SwingUtilities.invokeLater(() -> showStatus(status));
        }
    }

    private void showStatus(DashboardStatus status) {
        connection.setText("Connection: " + (status.connected() ? "Connected" : "Disconnected"));
        proximity.setText("Proximity: " + (status.proximity() == null ? "Unavailable" : status.proximity()));
        temperature.setText("Temperature: " + (status.temperatureC() == null ? "Unavailable" : status.temperatureC() + " C"));
        detection.setText("Object detected: " + (status.objectDetected() == null ? "Unknown" : status.objectDetected() ? "Yes" : "No"));
        count.setText("Detection events: " + status.detectionCount());
        warning.setText(status.temperatureC() != null && status.temperatureC() > temperatureThresholdC
                ? "WARNING: Overheating"
                : !status.connected() || status.temperatureC() == null
                        ? "Temperature warning: Unknown" : "Temperature warning: None");
    }
}