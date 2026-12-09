package com.robowatch.arm;


/** #102 Docs */

public interface ArmController {
	ArmState getState();

	boolean transitionTo(ArmState nextState);

}
