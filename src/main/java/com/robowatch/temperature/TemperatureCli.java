package com.robowatch.temperature;

import com.robowatch.mqtt.MqttTemperaturePublisher;
import org.eclipse.paho.client.mqttv3.MqttException;

import java.util.Scanner;

/**
 * Reads simulated temperatures, checks them against a threshold,
 * and optionally publishes them to an MQTT broker.
 */
public final class TemperatureCli {
    // The CLI only has a main method, so it does not need instances.
    private TemperatureCli() {
    }

    public static void main(String[] args) {
        // Require a threshold and allow an optional MQTT broker address.
        if (args.length < 1 || args.length > 2) {
            System.err.println("Usage: TemperatureCli <thresholdC> [brokerUri]");
            System.exit(2);
            return;
        }

        SafetyMonitor monitor;

        try {
            // Convert the first argument into a Celsius threshold.
            double thresholdC = Double.parseDouble(args[0]);

            // Create the monitor with the strategy used to check the threshold.
            monitor = new SafetyMonitor(thresholdC, new ThresholdAlertStrategy());
        } catch (IllegalArgumentException exception) {
            // Handles an invalid number or a non-finite threshold.
            System.err.println("Threshold must be a finite Celsius value.");
            System.exit(2);
            return;
        }

        // Create a publisher if a broker address was provided.
        // Otherwise, publisher is null and the CLI checks readings locally.
        try (MqttTemperaturePublisher publisher =
                     args.length == 2 ? new MqttTemperaturePublisher(args[1]) : null;
             Scanner input = new Scanner(System.in)) {

            System.out.println("Enter temperature readings in Celsius, one per line.");

            // Continue until the user ends the input.
            while (input.hasNextLine()) {
                try {
                    // Read one line and convert it into a temperature.
                    double temperatureC = Double.parseDouble(input.nextLine());

                    // Check whether the reading is above the threshold.
                    boolean overheating = monitor.isOverheating(temperatureC);
                    System.out.println("Overheating: " + overheating);

                    // Send valid readings when MQTT publishing is enabled.
                    if (publisher != null) {
                        publisher.publish(temperatureC);
                        System.out.println("Temperature published.");
                    }
                } catch (IllegalArgumentException exception) {
                    // Reject invalid or non-finite temperature readings.
                    System.err.println("Invalid reading. Enter a finite Celsius value.");
                } catch (MqttException exception) {
                    // Report a connection or publishing failure.
                    System.err.println("MQTT publish failed: " + exception.getMessage());
                }
            }
        } catch (MqttException | IllegalArgumentException exception) {
            // Report an error while creating or closing the publisher.
            System.err.println("MQTT client error: " + exception.getMessage());
            System.exit(2);
        }
    }
}
