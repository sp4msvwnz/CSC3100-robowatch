
package com.robowatch.mqtt;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TemperatureTimestampPropagationTest {

	@Test
    	void preservesPublisherTimestamp() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	Instant publishedAt = Instant.parse("2026-12-17T12:00:00Z");

        	subscriber.acceptTemperature(41.0, publishedAt);

        	assertEquals(41.0, subscriber.status().temperatureC());

        	assertEquals(publishedAt, subscriber.status().temperaturePublishedAt());
    	}

    	@Test
    	void preservesTimestampAfterProximityAndConnectionUpdates() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	Instant publishedAt = Instant.parse("2026-12-17T12:00:00Z");

        	subscriber.acceptTemperature(39.0, publishedAt);
        	subscriber.acceptProximity(5.0);
        	subscriber.connectionChanged(true);

        	assertEquals(publishedAt, subscriber.status().temperaturePublishedAt());
    	}

    	@Test
    	void legacyTemperatureHasNoPublisherTimestamp() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	subscriber.acceptTemperature(39.0);

        	assertNull(subscriber.status().temperaturePublishedAt());
    	}

    	@Test
    	void invalidTemperatureDoesNotReplacePreviousReading() {
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	Instant publishedAt = Instant.parse("2026-12-17T12:00:00Z");

        	subscriber.acceptTemperature(39.0, publishedAt);

        	RobotStatus previous = subscriber.status();

        	assertThrows(IllegalArgumentException.class,
                	() -> subscriber.acceptTemperature(Double.NaN, Instant.now()));

        	assertEquals(previous, subscriber.status());
    }
}

