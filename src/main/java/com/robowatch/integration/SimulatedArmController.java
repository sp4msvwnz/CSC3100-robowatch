package com.robowatch.integration;

import com.robowatch.arm.ArmController;
import com.robowatch.arm.ArmState;
import com.robowatch.arm.TransitionsRules;

/** In-memory arm state only; it does not control hardware. */
public final class SimulatedArmController implements ArmController {
    private final TransitionsRules rules = new TransitionsRules();
    private ArmState state = ArmState.IDLE;

    @Override
    public synchronized ArmState getState() {
        return state;
    }

    @Override
    public synchronized boolean transitionTo(ArmState next) {
        if (!rules.isAllowed(state, next)) {
            return false;
        }
        state = next;
        return true;
    }
}
