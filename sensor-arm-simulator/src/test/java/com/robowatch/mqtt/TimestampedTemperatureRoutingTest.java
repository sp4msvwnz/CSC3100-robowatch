package com.robowatch.mqtt;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * Testing for Routing Test
 *
 * @Author: Diego Martinez Parra
 * @Version: 1.0
 *
 */

class TimestampedTemperatureRoutingTest {

	@Test
    	void routesTimestampedTemperature() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	List<RuntimeException> errors = new ArrayList<>();

        	MqttSensorMessageHandler handler = new MqttSensorMessageHandler(subscriber, errors::add);

        	String payload ="{\"value\":39.0," + "\"timestamp\":\"2026-12-17T12:00:00Z\"}";

        	handler.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, payload);

        	assertTrue(errors.isEmpty());
    		assertEquals(Double.valueOf(39.0), subscriber.status().temperatureC());
        	assertEquals(1L, subscriber.status().temperatureRevision());

		assertEquals(java.time.Instant.parse("2026-12-17T12:00:00Z"),
				subscriber.status().temperaturePublishedAt());
    	}

    	@Test
    	void acceptsLegacyTemperatureMessages() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	List<RuntimeException> errors = new ArrayList<>();

        	MqttSensorMessageHandler handler = new MqttSensorMessageHandler(subscriber, errors::add);

        	handler.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, "{\"value\":41.0}");

        	assertTrue(errors.isEmpty());
        	assertEquals(Double.valueOf(41.0), subscriber.status().temperatureC());

		assertNull(subscriber.status().temperaturePublishedAt());

    	}

    	@Test
    	void rejectsInvalidTimestamp() {
      		MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	List<RuntimeException> errors = new ArrayList<>();

        	MqttSensorMessageHandler handler = new MqttSensorMessageHandler(subscriber, errors::add);

        	String payload = "{\"value\":39.0," + "\"timestamp\":\"invalid-date\"}";

        	handler.handle(MqttSensorMessageHandler.TEMPERATURE_TOPIC, payload);

        	assertEquals(1, errors.size());
        	assertNull(subscriber.status().temperatureC());
        	assertEquals(0L, subscriber.status().temperatureRevision());
    	}

    	@Test
    	void preservesExistingProximityBehavior() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	List<RuntimeException> errors = new ArrayList<>();

        	MqttSensorMessageHandler handler = new MqttSensorMessageHandler(subscriber, errors::add);

        	handler.handle(MqttSensorMessageHandler.PROXIMITY_TOPIC, "{\"value\":5.0}");

        	assertTrue(errors.isEmpty());
        	assertEquals(Double.valueOf(5.0), subscriber.status().proximity());
    	}
}
