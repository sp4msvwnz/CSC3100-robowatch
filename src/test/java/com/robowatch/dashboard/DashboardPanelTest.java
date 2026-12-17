package com.robowatch.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.robowatch.dashboard.DashboardStatus.ReadingState;
import com.robowatch.temperature.SafetyMonitor;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/**
 * Tests dashboard readings and warning displays.
 *
 * @author Omar C
 */
class DashboardPanelTest {
    @Test
    void showsUnavailableThenUpdatesAndWarnsAtConfiguredThreshold() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardPanel panel = new DashboardPanel(40);
            assertEquals("Connection: Disconnected", text(panel, 0));
            assertEquals("Temperature: Unavailable", text(panel, 2));
            panel.updateStatus(new DashboardStatus(12.0, 41.0, true, 3, true, ReadingState.CURRENT, ReadingState.CURRENT));
            assertEquals("Connection: Connected", text(panel, 0));
            assertEquals("Object detected: Yes", text(panel, 3));
            assertEquals("Detection events: 3", text(panel, 4));
            assertEquals("WARNING: Overheating", text(panel, 5));
            panel.updateStatus(new DashboardStatus(null, 40.0, null, 3, false, ReadingState.UNAVAILABLE, ReadingState.UNAVAILABLE));
            assertEquals("Temperature warning: Unknown", text(panel, 5));
            assertEquals("Object detected: Unknown", text(panel, 3));
            panel.updateStatus(new DashboardStatus(null, 40.0, null, 3, true, ReadingState.UNAVAILABLE, ReadingState.CURRENT));
            assertEquals("Temperature warning: None", text(panel, 5));
            panel.updateStatus(new DashboardStatus(null, 40.0, null, 3, true, ReadingState.UNAVAILABLE, ReadingState.STALE));
            assertEquals("Temperature: Stale (last: 40.0 C)", text(panel, 2));
            assertEquals("Temperature warning: Unknown", text(panel, 5));
        });
    }

    @Test
    void usesSharedTemperaturePolicy() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardPanel panel = new DashboardPanel(new SafetyMonitor(40, (value, threshold) -> value >= threshold));
            panel.updateStatus(new DashboardStatus(null, 40.0, null, 0, true, ReadingState.UNAVAILABLE, ReadingState.CURRENT));
            assertEquals("WARNING: Overheating", text(panel, 5));
        });
    }

    @Test
    void showsStaleProximityAndUnknownDetectionWhenSensorIsNotCurrent() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardPanel panel = new DashboardPanel(40);
            panel.updateStatus(new DashboardStatus(5.0, null, null, 2, true,
                    ReadingState.STALE, ReadingState.UNAVAILABLE));
            assertEquals("Proximity: Stale (last: 5.0)", text(panel, 1));
            assertEquals("Object detected: Unknown", text(panel, 3));
            assertEquals("Detection events: 2", text(panel, 4));
            panel.updateStatus(DashboardStatus.unavailable());
            assertEquals("Connection: Disconnected", text(panel, 0));
            assertEquals("Proximity: Unavailable", text(panel, 1));
            assertEquals("Temperature: Unavailable", text(panel, 2));
            assertEquals("Object detected: Unknown", text(panel, 3));
        });
    }

    private String text(DashboardPanel panel, int index) {
        return ((JLabel) panel.getComponent(index)).getText();
    }
}
