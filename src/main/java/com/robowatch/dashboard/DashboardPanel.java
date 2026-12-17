package com.robowatch.dashboard;

import com.robowatch.temperature.SafetyMonitor;
import com.robowatch.temperature.ThresholdAlertStrategy;
import java.awt.GridLayout;
import java.util.Objects;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Story #15 */
import com.robowatch.common.SafetyState;
import com.robowatch.temperature.TemperatureSafetyDecision;

/**
 * Displays sensor readings, detection status, and temperature warnings.
 *
 * @author Omar C
 */
public final class DashboardPanel extends JPanel {
    private final JLabel connection = new JLabel();
    private final JLabel proximity = new JLabel();
    private final JLabel temperature = new JLabel();
    private final JLabel detection = new JLabel();
    private final JLabel count = new JLabel();
    private final JLabel warning = new JLabel();
    private final SafetyMonitor temperatureSafety;

    /** story #15 */
    private final TemperatureSafetyDecision safetyDecision;
    private SafetyState lastUnsafeState;


    public DashboardPanel(double temperatureThresholdC) {
        this(new SafetyMonitor(temperatureThresholdC, new ThresholdAlertStrategy()));
    }

    public DashboardPanel(SafetyMonitor temperatureSafety) {
	    this(temperatureSafety, null);
    }
    public DashboardPanel(SafetyMonitor temperatureSafety, TemperatureSafetyDecision safetyDecision) {
	    this.temperatureSafety = Objects.requireNonNull(temperatureSafety, "temperatureSafety");
	    this.safetyDecision = safetyDecision;

	    setLayout(new GridLayout(0,1));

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
        proximity.setText("Proximity: " + formatReading(status.proximity(), status.proximityState(), ""));
        temperature.setText("Temperature: " + formatReading(status.temperatureC(), status.temperatureState(), " C"));
        detection.setText("Object detected: " + (status.objectDetected() == null ? "Unknown" : status.objectDetected() ? "Yes" : "No"));
        count.setText("Detection events: " + status.detectionCount());
	/** Story #15 -- safety alert */
	if (safetyDecision == null) {
		if (status.temperatureState() != DashboardStatus.ReadingState.CURRENT) {
			warning.setText("Temperature warning: Unknown");
		} else if (temperatureSafety.isOverheating(status.temperatureC())) {
			warning.setText("WARNING: Overheating");
		} else {
			warning.setText("Temperature warning: None");

		}
		return;
	}

	if (status.temperatureState() == DashboardStatus.ReadingState.CURRENT) {
		SafetyState state = safetyDecision.evaluate(status.temperatureC());
		lastUnsafeState = state == SafetyState.NORMAL ? null : state;

		switch (state) {
			case NORMAL -> warning.setText("Safety: NORMAL - Temperature safe");

			case WARNING -> warning.setText("Safety: WARNING - Temperature elevated");

			case STOPPED -> warning.setText("Safety: STOPPED - Critical temperature");
		}
	} else if (lastUnsafeState != null) {

		warning.setText(
			"Safety: " + lastUnsafeState 
			       + " - Last confirmed unsafe; awaiting safe reading");
	} else { warning.setText("Safety: UNKNOWN - No current temperature");

    	}
    }
    private String formatReading(Double value, DashboardStatus.ReadingState state, String unit) {
        return switch (state) {
            case CURRENT -> value + unit;
            case STALE -> "Stale (last: " + value + unit + ")";
            case UNAVAILABLE -> "Unavailable";
        };
    }
}
