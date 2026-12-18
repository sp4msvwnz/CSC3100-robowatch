package com.robowatch.mqtt;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

	@Test
	void acceptsTimestampedProximityMessagesAndRejectsInvalidInput() {

   	 MqttSensorSubscriber subscriber =
            	new MqttSensorSubscriber();

    	List<RuntimeException> errors =
            	new ArrayList<>();

   	 MqttSensorMessageHandler handler =
            	new MqttSensorMessageHandler(
                    	subscriber, errors::add);

    	String timestamp = "2026-12-18T00:40:00Z";

    	// Object inside the pickup zone.
    	String inside = "{\"distance\":5,"
            	+ "\"objectDetected\":true,"
            	+ "\"timestamp\":\"" + timestamp + "\"}";

    	handler.handle(
            	MqttSensorMessageHandler.PROXIMITY_TOPIC,
            	inside);

    	assertEquals(5.0, subscriber.status().proximity());

    	assertTrue(errors.isEmpty());

    	// Object outside the pickup zone.
    	String outside = "{\"distance\":15,"
            	+ "\"objectDetected\":false,"
            	+ "\"timestamp\":\"" + timestamp + "\"}";

    	handler.handle(
            	MqttSensorMessageHandler.PROXIMITY_TOPIC,
            	outside);

    	assertEquals(15.0, subscriber.status().proximity());

    	// Invalid negative distance must be rejected.
    	String invalid = "{\"distance\":-1,"
            	+ "\"objectDetected\":false,"
            	+ "\"timestamp\":\"" + timestamp + "\"}";

    	handler.handle(
            	MqttSensorMessageHandler.PROXIMITY_TOPIC,
            	invalid);

    	// Last valid measurement must remain unchanged.
    	assertEquals(15.0, subscriber.status().proximity());

    	assertEquals(1, errors.size());
	}

}
