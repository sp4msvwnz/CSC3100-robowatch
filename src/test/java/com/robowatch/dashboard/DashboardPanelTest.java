package com.robowatch.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class DashboardPanelTest {
    @Test
    void showsUnavailableThenUpdatesAndWarnsAtConfiguredThreshold() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DashboardPanel panel = new DashboardPanel(40);
            assertEquals("Connection: Disconnected", text(panel, 0));
            assertEquals("Temperature: Unavailable", text(panel, 2));
            panel.updateStatus(new DashboardStatus(12.0, 41.0, true, 3, true));
            assertEquals("Connection: Connected", text(panel, 0));
            assertEquals("Object detected: Yes", text(panel, 3));
            assertEquals("Detection events: 3", text(panel, 4));
            assertEquals("WARNING: Overheating", text(panel, 5));
            panel.updateStatus(new DashboardStatus(null, 40.0, null, 3, false));
            assertEquals("Temperature warning: Unknown", text(panel, 5));
            assertEquals("Object detected: Unknown", text(panel, 3));
            panel.updateStatus(new DashboardStatus(null, 40.0, null, 3, true));
            assertEquals("Temperature warning: None", text(panel, 5));
        });
    }

    private String text(DashboardPanel panel, int index) {
        return ((JLabel) panel.getComponent(index)).getText();
    }
}
