package com.robowatch.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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

}
