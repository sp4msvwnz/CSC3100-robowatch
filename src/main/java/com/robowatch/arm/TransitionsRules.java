package com.robowatch.arm;

public final class TransitionsRules implements ArmTransitionPolicy {

	@Override
	public boolean isAllowed(ArmState current, ArmState next) {
	
		if (current == null || next == null) {
			return false;
		
		}
	

		if (current == next) { /** if same state, then wont change */
			return false;
		
		
		}

		if (next == ArmState.STOPPED) {return true;}


		/** THE 5 STATES OF THE ROBOT ARM */

		return switch (current) {
			case IDLE -> next == ArmState.OBJECT_DETECTED;

			case OBJECT_DETECTED -> next == ArmState.PICKING_UP || next == ArmState.IDLE;

			case PICKING_UP -> next == ArmState.PLACING;

			case PLACING -> next == ArmState.IDLE;

			case STOPPED -> next == ArmState.IDLE;
		
		};
	}


}
