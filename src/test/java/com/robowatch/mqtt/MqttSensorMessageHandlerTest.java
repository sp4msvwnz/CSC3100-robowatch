package com.robowatch.mqtt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests MQTT sensor message routing and validation.
 *
 * @author Omar C
 */
class MqttSensorMessageHandlerTest {
    @Test
    void routesSensorTopicsAndLeavesStatusUnchangedForInvalidMessages() {
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        List<RuntimeException> errors = new ArrayList<>();
        MqttSensorMessageHandler handler = new MqttSensorMessageHandler(subscriber, errors::add);

        handler.handle(MqttSensorMessageHandler.PROXIMITY_TOPIC, "{\"value\":5}");
        handler.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, "{\"value\":39}");
        assertEquals(new RobotStatus(5.0, 39.0, false, 1, 1), subscriber.status());

        handler.handle(MqttSensorMessageHandler.PROXIMITY_TOPIC, "{\"value\":-1}");
        handler.handle("robowatch/unknown", "{\"value\":1}");
        assertEquals(new RobotStatus(5.0, 39.0, false, 1, 1), subscriber.status());
        assertEquals(2, errors.size());
    }
}
