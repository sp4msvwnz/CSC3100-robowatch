package com.robowatch.temperature;

import com.robowatch.arm.ArmController;
import com.robowatch.common.SafetyState;

import java.util.Objects;

/** 
 * Classifies what type of readings we are getting into the safety states
 * @Author: Diego MArtinez PArra
 * @Version: 1.0
 */

public final class TemperatureSafetyDecision {
	private final TemperatureSafetyLimits limits;
	private final SafetyMonitor criticalMonitor;

	public TemperatureSafetyDecision(TemperatureSafetyLimits limits) {
		this.limits = Objects.requireNonNull(limits, "limits");

		this.criticalMonitor = new SafetyMonitor(limits.criticalC(), new ThresholdAlertStrategy());
	}

	public SafetyState evaluate(double temperatureC) {
		if (!Double.isFinite(temperatureC)) {
			throw new IllegalArgumentException("Tempretature must be finite");
		}

		if (criticalMonitor.isOverheating(temperatureC)) {
			return SafetyState.STOPPED;
		}
		
		if (temperatureC > limits.warningC()) {
			return SafetyState.WARNING;
		}

		return SafetyState.NORMAL;
	}

	public SafetyState evaluateAndApply(double temperatureC, ArmController arm) {
		Objects.requireNonNull(arm, "arm");

		SafetyState result = evaluate(temperatureC);

		if (result == SafetyState.STOPPED) {
			criticalMonitor.stopIfOverheating(temperatureC, arm);
		}

		return result;
	}
}
