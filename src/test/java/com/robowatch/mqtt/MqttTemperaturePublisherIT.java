package com.robowatch.mqtt;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks that the temperature publisher sends a valid reading
 * through the MQTT broker.
 */
class MqttTemperaturePublisherIT {

    @Test
    void publishesTemperatureToBroker() throws Exception {
        // Connect to the Docker broker running on this computer.
        String brokerUri = "tcp://localhost:1883";
        String topic = "robowatch/sensors/temperature";

        // The subscriber puts the received message in this queue.
        ArrayBlockingQueue<MqttMessage> received = new ArrayBlockingQueue<>(1);

        // Create a subscriber with a unique client ID.
        MqttClient subscriber = new MqttClient(
                brokerUri,
                MqttClient.generateClientId(),
                new MemoryPersistence()
        );

        try {
            subscriber.connect();

            // Subscribe before publishing so the test can receive the reading.
            subscriber.subscribe(topic, 1, (receivedTopic, message) -> {
                received.offer(message);
            });

            // Create the publisher and send a simulated 85°C reading.
            try (MqttTemperaturePublisher publisher =
                         new MqttTemperaturePublisher(brokerUri)) {
                publisher.publish(85.0);

                // Wait up to five seconds for the message.
                MqttMessage message = received.poll(5, TimeUnit.SECONDS);
                assertNotNull(message, "Subscriber did not receive a message");

                // Decode the MQTT payload and parse it as JSON.
                String payload = new String(
                        message.getPayload(), StandardCharsets.UTF_8
                );
                JsonObject json = JsonParser.parseString(payload).getAsJsonObject();

                // The team's contract requires exactly one field: value.
                assertEquals(1, json.size());
                assertEquals(85.0, json.get("value").getAsDouble());
            }
        } finally {
            // Disconnect and release the subscriber after the test.
            if (subscriber.isConnected()) {
                subscriber.disconnect();
            }
            subscriber.close();
        }
    }
}
