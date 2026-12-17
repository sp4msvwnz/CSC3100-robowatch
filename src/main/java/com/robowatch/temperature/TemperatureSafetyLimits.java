package com.robowatch.temperature;

/**
 *
 * @author: Diego Martinez Parra
 * @Version: 1.0
 *
 */

public record TemperatureSafetyLimits(double warningC, double criticalC) {
	public TemperatureSafetyLimits {
		if (!Double.isFinite(warningC) || !Double.isFinite(criticalC)) {
			throw new IllegalArgumentException(
					"Temperature limits must be finite");
		}

		if (warningC >= criticalC) {
			throw new IllegalArgumentException("warning limit must be below critical limit");
		}
	}
}
