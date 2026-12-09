package com.robowatch.arm;

public enum ArmState {
	
	/** The Arm should be waiting --- it must detect the movement before picking up */
	IDLE,

	/* An Object is detected */
	OBJECT_DETECTED,

	/*  Picking up */
	PICKING_UP,

	/** Placing Object */
	PLACING,

	/** What if it Stopped */

	STOPPED

}
