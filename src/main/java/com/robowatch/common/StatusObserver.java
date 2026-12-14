package com.robowatch.common;

/**
 * Connecting components that receives robot status change notificiations
 * Observer Pattern implementation
 *
 * @author Diego Martinez Parra
 * @version 1.0
 *
 */

public interface StatusObserver {
	
	void onStatusChanged(RobotStatus status);
	/* it wont return anything | status the update, 
	 * callend whenever the status changes */



}
