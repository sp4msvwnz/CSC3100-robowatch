package com.robowatch.dashboard;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class DashboardApp {
    private static final double DEFAULT_TEMPERATURE_THRESHOLD_C = 60.0;

    private DashboardApp() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("RoboWatch");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new DashboardPanel(DEFAULT_TEMPERATURE_THRESHOLD_C));
            frame.setSize(640, 360);
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }
}
