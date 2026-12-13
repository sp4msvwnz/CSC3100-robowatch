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
	
	private final Double distance;
	private final Double temperature;
	private final boolean objectDetected;
	private final ArmState armState;
	private final SafetyState safetyState;
	private final Instant timestamp;
/*Note: I realize that `final` prevents from being reassigned... cant modify */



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

}




