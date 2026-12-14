package com.robowatch.common;

import com.robowatch.arm.ArmState;
import java.time.Instant;

/**
 * Shared Status Info. Robotwatch robot
 *
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */


public class RobotStatus {
	
	private  Double distance;
	private  Double temperature;
	private  boolean objectDetected;
	private  ArmState armState;
	private  SafetyState safetyState;
	private  Instant timestamp;



	/* Constructor */

	public RobotStatus() {

		this.distance = null;
		this.temperature = null;

		/* if object is not detected */
		this.objectDetected = false;
	
		/* Initial state */
		this.armState = ArmState.STOPPED;

		/* Unknown =/ safe */
		this.safetyState = SafetyState.WARNING;

		/* timestamp */ 
		this.timestamp = null;
	}
	
	/* Getters */

	public Double getDistance() {
		return distance;
	}

	public Double getTemperature() {
		return temperature;
	}

	public boolean isObjectDetected() {
		return objectDetected;
	}

	public ArmState getArmState() {
		return armState;
	}

	public SafetyState getSafetyState() {
		return safetyState;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void updateStatus(
			Double distance,
			Double temperature,
			boolean objectDetected,
			ArmState armState,
			SafetyState safetyState,
			Instant timestamp) {

		this.distance = distance;
		this.temperature = temperature;
		this.objectDetected = objectDetected;
		this.armState = java.util.Objects.requireNonNull(armState);
		this.safetyState = java.util.Objects.requireNonNull(safetyState);
		this.timestamp = timestamp;
	}

}




