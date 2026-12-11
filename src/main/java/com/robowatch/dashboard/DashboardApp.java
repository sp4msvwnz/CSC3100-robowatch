package com.robowatch.dashboard;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class DashboardApp {
    private DashboardApp() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Provide the temperature warning threshold in Celsius");
        }
        double thresholdC = Double.parseDouble(args[0]);
        if (!Double.isFinite(thresholdC)) {
            throw new IllegalArgumentException("Temperature threshold must be finite");
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("RoboWatch");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new DashboardPanel(thresholdC));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}