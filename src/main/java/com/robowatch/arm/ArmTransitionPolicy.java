package com.robowatch.arm;

public interface ArmTransitionPolicy {
	
	boolean isAllowed(ArmState current, ArmState next);


}
