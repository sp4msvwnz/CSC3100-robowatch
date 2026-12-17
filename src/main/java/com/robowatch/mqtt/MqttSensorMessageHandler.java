package com.robowatch.mqtt;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Validates and routes MQTT sensor messages to the subscriber.
 *
 * @author Omar C
 */
public final class MqttSensorMessageHandler {
    public static final String PROXIMITY_TOPIC = "robowatch/sensors/proximity";
    public static final String TEMPERATURE_TOPIC = "robowatch/sensors/temperature";

    private final MqttSensorSubscriber subscriber;
    private final Consumer<RuntimeException> errorHandler;

    public MqttSensorMessageHandler(MqttSensorSubscriber subscriber,
                                    Consumer<RuntimeException> errorHandler) {
        this.subscriber = Objects.requireNonNull(subscriber, "subscriber");
        this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler");
    }

    public void handle(String topic, String payload) {
        if (!PROXIMITY_TOPIC.equals(topic) && !TEMPERATURE_TOPIC.equals(topic)) {
            errorHandler.accept(new IllegalArgumentException("Unsupported sensor topic: " + topic));
            return;
        }
        try {
            double value = SensorMessageParser.parseValue(payload);
            if (PROXIMITY_TOPIC.equals(topic)) {
                subscriber.acceptProximity(value);
            } else {
                subscriber.acceptTemperature(value);
            }
        } catch (IllegalArgumentException error) {
            errorHandler.accept(new IllegalArgumentException(
                    "Ignoring invalid MQTT sensor message on " + topic + ": " + error.getMessage(), error));
        }
    }
}
