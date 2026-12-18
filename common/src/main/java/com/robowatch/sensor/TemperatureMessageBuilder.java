package com.robowatch.sensor;

import java.time.Instant;

/** 
 * Creates Validated Temperature sensor readings
 *
 * @author: Diego Martinez Parra
 * @version: 1.0
 *
 */

public final class TemperatureMessageBuilder {

	private TemperatureMessageBuilder() {
	}

	public static SensorReading build(double value, Instant receivedAt) {
		return SensorDataValidator.temperature(value, receivedAt);
	}
}
