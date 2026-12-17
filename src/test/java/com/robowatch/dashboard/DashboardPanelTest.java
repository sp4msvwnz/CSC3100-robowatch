package com.robowatch.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.robowatch.dashboard.DashboardStatus.ReadingState;
import com.robowatch.temperature.SafetyMonitor;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** User Story #13 */
import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import javax.swing.JFrame;
import org.junit.jupiter.api.Assumptions;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** User Story #15 */
import com.robowatch.temperature.TemperatureSafetyDecision;
import com.robowatch.temperature.TemperatureSafetyLimits;
import com.robowatch.temperature.ThresholdAlertStrategy;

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




    /** User Story #13 - test cases */

/**
 * Story #13 - Task #45
 * Verifies default dashboard information.
 */
@Test
void showsDefaultInformationBeforeMqttReadings() throws Exception {

    SwingUtilities.invokeAndWait(() -> {

        DashboardPanel panel = new DashboardPanel(40);

        assertInstanceOf(GridLayout.class, panel.getLayout());

        assertEquals(6, panel.getComponentCount());

        assertEquals(
                "Connection: Disconnected",
                text(panel, 0));

        assertEquals(
                "Proximity: Unavailable",
                text(panel, 1));

        assertEquals(
                "Temperature: Unavailable",
                text(panel, 2));

        assertEquals(
                "Object detected: Unknown",
                text(panel, 3));

        assertEquals(
                "Detection events: 0",
                text(panel, 4));

        assertEquals(
                "Temperature warning: Unknown",
                text(panel, 5));
    });
}

	/**
 	* Story #13 - Task #45
 	* Verifies basic Swing window opening and closing.
 	*/
	@Test
	void swingWindowOpensAndClosesWithoutMqtt() throws Exception {

    		Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

   		 SwingUtilities.invokeAndWait(() -> {

       		 JFrame frame = new JFrame("RoboWatch - Dashboard");

        	try {
            		frame.setDefaultCloseOperation(
                   		 JFrame.DISPOSE_ON_CLOSE);

           			 frame.setLayout(new BorderLayout());

           			 frame.add(new DashboardPanel(40), BorderLayout.CENTER);

           			 frame.add( new JLabel("Arm: IDLE"), BorderLayout.SOUTH);

            			frame.pack();
            			frame.setVisible(true);

            			assertTrue(frame.isVisible());
            			assertTrue(frame.isDisplayable());

        	} finally {
            	frame.dispose();
       		 }

        	assertFalse(frame.isDisplayable());
    		});
	}

	/** User Story #15 */
	@Test
	void displaysAndRetainsSafetyAlertsUnitlSafeUpdate() throws Exception {
		SwingUtilities.invokeAndWait(() -> {
			DashboardPanel panel = new DashboardPanel(
				new SafetyMonitor(40, new ThresholdAlertStrategy()),
				new TemperatureSafetyDecision(new TemperatureSafetyLimits(38, 40)));

			panel.updateStatus(new DashboardStatus(null, 39.0, null, 0, true,
						ReadingState.UNAVAILABLE,
						ReadingState.CURRENT));
			assertEquals("Safety: WARNING - Temperature elevated", text(panel, 5));
			
			panel.updateStatus(new DashboardStatus(null, 41.0, null, 0, true,
						ReadingState.UNAVAILABLE,
						ReadingState.CURRENT));
			assertEquals("Safety: STOPPED - Critical temperature", text(panel, 5));

			panel.updateStatus(new DashboardStatus(null, 41.0, null, 0, true,
						ReadingState.UNAVAILABLE,
						ReadingState.STALE));
			assertEquals(
				"Safety: STOPPED - Last confirmed unsafe; awaiting safe reading",
					text(panel, 5));
			panel.updateStatus(new DashboardStatus(null, 35.0, null, 0, true,
						ReadingState.UNAVAILABLE,
						ReadingState.CURRENT));
			assertEquals("Safety: NORMAL - Temperature safe", text(panel, 5));
		});
	}
}
