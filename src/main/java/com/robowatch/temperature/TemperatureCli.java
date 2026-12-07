package com.robowatch.temperature;

import java.util.Scanner;

public final class TemperatureCli {
    private TemperatureCli() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: TemperatureCli <thresholdC>");
            System.exit(2);
            return;
        }

        SafetyMonitor monitor;
        try {
            double thresholdC = Double.parseDouble(args[0]);
            monitor = new SafetyMonitor(thresholdC, new ThresholdAlertStrategy());
        } catch (IllegalArgumentException exception) {
            System.err.println("Threshold must be a finite Celsius value.");
            System.exit(2);
            return;
        }

        System.out.println("Enter temperature readings in Celsius, one per line.");
        try (Scanner input = new Scanner(System.in)) {
            while (input.hasNextLine()) {
                try {
                    double temperatureC = Double.parseDouble(input.nextLine());
                    System.out.println("Overheating: " + monitor.isOverheating(temperatureC));
                } catch (IllegalArgumentException exception) {
                    System.err.println("Invalid reading. Enter a finite Celsius value.");
                }
            }
        }
    }
}
