package com.robowatch.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


import com.robowatch.arm.ArmState;
import java.time.Instant;
import java.util.*;
import java.lang.Double;


/** 
 * Administrates the shared robot status and its observers.
 * Observer Pattern,
 *
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */

public class RobotStatusStore {

	private RobotStatus currentStatus; /* latest */
	private final List<StatusObserver> observers; /* status changes */

	/* constructor --> important for the storing of informatiom=/data */

	public RobotStatusStore() {
		this.currentStatus = new RobotStatus();
		this.observers = new ArrayList<>();
	}

	/**
	 * Now here is where the observer feature initiates
	 * @parm observer --> register | implementation to
	 * synchronized
	 */
	public synchronized void addObserver(StatusObserver observer) {
		Objects.requireNonNull(observer, "Observer cannot be null");

		if (!observers.contains(observer)) {
			observers.add(observer);
		}
	}

	/**
	 * Second part of the observer/ registeres
	 *
	 * @param observer --> removes the observer
	 */
	public synchronized void removeObserver(StatusObserver observer) {
		observers.remove(observer);
	}

	public synchronized RobotStatus getStatus() {
		return copyStatus(currentStatus);
	}

	public void updateStatus(
			Double distance,
			Double temperature,
			boolean objectDetected,
			ArmState armState,
			SafetyState safetyState,
			Instant timestamp) {
		
		/** states must be verified before it changes */
		Objects.requireNonNull(armState, "armState");
		Objects.requireNonNull(safetyState, "safetyState");

		RobotStatus snapshot;
		List<StatusObserver> listeners;

		synchronized (this) { /** what are the existing states? */
			currentStatus.updateStatus(
					distance,
					temperature,
					objectDetected,
					armState,
					safetyState,
					timestamp);

			snapshot = copyStatus(currentStatus); /** save copy */
			listeners = new ArrayList<>(observers); /** copy obs. */
		}

		for (StatusObserver observer : listeners) { /** lest notify */
			observer.onStatusChanged(copyStatus(snapshot));
		}

	}

	/** Lets now copy status so it its easier to devide the information we have so far
	 * This will allow the programt not to crash or catch any errors
	 * we will then ultimate implement the following:
	 * @param what is the original status --> copy
	 * Why we need a copy: It is easier to
	 * @return copied status
	 * It is easier to manage copy status rather than change or modify the originals
	 */
	private RobotStatus copyStatus(RobotStatus original) {
		
		RobotStatus copy = new RobotStatus();

		copy.updateStatus(
				original.getDistance(),
				original.getTemperature(),
				original.isObjectDetected(),
				original.getArmState(),
				original.getSafetyState(),
				original.getTimestamp()
				);
		return copy;
	}

}
