package com.robowatch.dashboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.Component;
import java.awt.Container;
import java.util.OptionalDouble;
import java.util.concurrent.FutureTask;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class DashboardPanelTest {
    @Test
    void showsUnavailableValuesAndConnectionLossInitially() throws Exception {
        DashboardPanel panel = onEdt(() -> new DashboardPanel(60.0));

        assertEquals("Unavailable", text(panel, "proximityValue"));
        assertEquals("Unavailable", text(panel, "temperatureValue"));
        assertEquals("Connection lost", text(panel, "connectionValue"));
        assertEquals("Temperature unavailable", text(panel, "safetyValue"));
    }

    @Test
    void displaysReadingsDetectionCountAndSafeTemperature() throws Exception {
        DashboardPanel panel = onEdt(() -> new DashboardPanel(60.0));
        DashboardStatus status = new DashboardStatus(
                OptionalDouble.of(12.4),
                OptionalDouble.of(60.0),
                true,
                8,
                true);

        onEdt(() -> {
            panel.updateStatus(status);
            return null;
        });

        assertEquals("12.4 cm", text(panel, "proximityValue"));
        assertEquals("60.0 °C", text(panel, "temperatureValue"));
        assertEquals("Object detected", text(panel, "objectValue"));
        assertEquals("8", text(panel, "detectionCountValue"));
        assertEquals("Connected", text(panel, "connectionValue"));
        assertEquals("Temperature safe", text(panel, "safetyValue"));
    }

    @Test
    void warnsWhenTemperatureExceedsConfiguredThreshold() throws Exception {
        DashboardPanel panel = onEdt(() -> new DashboardPanel(60.0));

        onEdt(() -> {
            panel.updateStatus(new DashboardStatus(
                    OptionalDouble.empty(),
                    OptionalDouble.of(60.1),
                    false,
                    0,
                    true));
            return null;
        });

        assertEquals("OVERHEATING", text(panel, "safetyValue"));
        assertEquals("Unavailable", text(panel, "proximityValue"));
    }

    @Test
    void rejectsInvalidReadingsAndThresholds() {
        assertThrows(IllegalArgumentException.class, () -> new DashboardPanel(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new DashboardStatus(
                OptionalDouble.of(-1),
                OptionalDouble.empty(),
                false,
                0,
                false));
        assertThrows(IllegalArgumentException.class, () -> new DashboardStatus(
                OptionalDouble.empty(),
                OptionalDouble.empty(),
                false,
                -1,
                false));
    }

    private static String text(Container container, String name) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel label && name.equals(label.getName())) {
                return label.getText();
            }
            if (component instanceof Container child) {
                String found = text(child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T> T onEdt(EdtCall<T> call) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            return call.run();
        }
        FutureTask<T> task = new FutureTask<>(call::run);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    @FunctionalInterface
    private interface EdtCall<T> {
        T run() throws Exception;
    }
}
