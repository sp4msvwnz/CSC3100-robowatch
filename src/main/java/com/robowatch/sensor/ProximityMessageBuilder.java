package com.robowatch.sensor;

import java.time.Instant;

/** 
 * Creates validated Proximity Sesnsor Readings
 * @author Diego Martinez Parra
 * @version: 1.0
 */

public final class ProximityMessageBuilder {

	private ProximityMessageBuilder() {
	}

	public static SensorReading build(double value, Instant receivedAt) {
		return SensorDataValidator.proximity(value, receivedAt);
	
	}
}
