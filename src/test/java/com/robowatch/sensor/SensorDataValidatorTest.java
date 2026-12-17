package com.robowatch.sensor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;

/** 
 * Testing
 * @Author: Diego MAartinez Parra
 * Version: 1.0
 *
 */

public class SensorDataValidatorTest {
	private final Instant timestamp = Instant.parse("2026-12-16T12:00:00Z");

	@Test
	void createsValidProximityReading() {
		SensorReading reading = SensorDataValidator.proximity(15.5, timestamp);

		assertEquals(15.5, reading.value());
		assertEquals(timestamp, reading.receivedAt());
	}

	@Test
	void createsValidTemperatureReading() {
		SensorReading reading = SensorDataValidator.temperature(-5.0, timestamp);

		assertEquals(-5, reading.value());
		assertEquals(timestamp, reading.receivedAt());
	}

	@Test
	void rejectsInvalidNumber() {
		assertThrows(IllegalArgumentException.class,
				() -> SensorDataValidator.proximity(Double.NaN, timestamp));

		assertThrows(IllegalArgumentException.class, 
				() -> SensorDataValidator.temperature(
								      Double.POSITIVE_INFINITY,
								      timestamp));
	}

	@Test
	void rejectsMissingTimestamp() {
		assertThrows(NullPointerException.class,
				() -> SensorDataValidator.proximity(10.0, null));

		assertThrows(NullPointerException.class, 
				() -> SensorDataValidator.temperature(25.0, null));
	}




}
