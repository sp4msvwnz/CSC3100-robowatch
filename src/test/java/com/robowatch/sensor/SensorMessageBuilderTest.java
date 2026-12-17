package com.robowatch.sensor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import java.time.Instant;

public class SensorMessageBuilderTest {
	private final Instant timestamp = Instant.parse("2026-12-16T12:00:00Z");

	@Test
	void createsProximityMessage() {
		SensorReading reading = ProximityMessageBuilder.build(15.5, timestamp);

		assertEquals(15.5, reading.value());
		assertEquals(timestamp, reading.receivedAt());
	}

	@Test
	void createsTemperatureMessage() {
		SensorReading reading = TemperatureMessageBuilder.build(-5.0, timestamp);

		assertEquals(-5.0, reading.value());
		assertEquals(timestamp, reading.receivedAt());
	}

	@Test
	void rejectsNegativeProximity() {
		assertThrows(IllegalArgumentException.class,
				() -> ProximityMessageBuilder.build(-1.0, timestamp));
	}

	@Test
	void rejectsInvalidSensorValues() {
		assertThrows(IllegalArgumentException.class,
				() -> ProximityMessageBuilder.build(Double.NaN, timestamp));
		
		assertThrows(IllegalArgumentException.class,
				() -> TemperatureMessageBuilder.build(Double.POSITIVE_INFINITY,
								      timestamp));
	}

	@Test
	void rejectsMissingTimestamp() {
		assertThrows(NullPointerException.class,
				() -> ProximityMessageBuilder.build(10.0, null));

		assertThrows(NullPointerException.class,
				() -> TemperatureMessageBuilder.build(25.0, null));
	}
}
