package com.robowatch.mqtt;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;

/**
 *
 * Testing Temperature Readings
 * @author: Diego Martinez Parra
 * @version: 1.0
 *
 */


class TemperatureMqttPayloadTest {
	private final Instant timestamp = Instant.parse("2026-12-17T12:00:00Z");

	@Test 
	void acceptsNormalTemperatureWithTimestamp() {
        	String payload ="{\"value\":39.0,\"timestamp\":\"2026-12-17T12:00:00Z\"}";

		TemperatureMqttPayload message = TemperatureMqttPayload.parse(payload);

        	assertEquals(39.0, message.value());
		assertEquals(timestamp, message.timestamp());
    	}

   	 @Test
   	 void acceptsHighTemperaturesWithTimestamp() {
	    	String payload = "{\"value\":41.0,\"timestamp\":\"2026-12-17T12:00:00Z\"}";
	
		TemperatureMqttPayload message = TemperatureMqttPayload.parse(payload);


	    	assertEquals(41.0, message.value());
		assertEquals(timestamp, message.timestamp());

	 }


    	@Test
    	void rejectsInvalidTemperature() {
        	String payload ="{\"value\":1e999,\"timestamp\":\"2026-12-17T12:00:00Z\"}";
		
		IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
				() -> TemperatureMqttPayload.parse(payload));

		assertTrue(error.getMessage().contains("finite"));
   	 }

    	@Test
    	void rejectsInvalidTimestamp() {
        	String payload = "{\"value\":39.0,\"timestamp\":\"invalid-date\"}";
		
		IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
				() -> TemperatureMqttPayload.parse(payload));
		assertTrue(error.getMessage().contains("timestamp"));

   	 }

	 @Test
	 void rejectsMissingTimestamp() {
		 String payload = "{\"value\":39.0";

		 assertThrows(IllegalArgumentException.class,
				 () -> TemperatureMqttPayload.parse(payload));
	}

	@Test 
	void serializesTemperatureWithTimestamp() {
		TemperatureMqttPayload original = new TemperatureMqttPayload(39.0, timestamp);

		String json = original.toJson();

		TemperatureMqttPayload restored = TemperatureMqttPayload.parse(json);

		assertEquals(original, restored);
	}
}
