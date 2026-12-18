
package com.robowatch.arm;

import com.robowatch.integration.SimulatedArmController;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PublishingArmControllerTest {

	@Test
    	void publishesSuccessfulStateChangesOnly() {
        	List<ArmState> published = new ArrayList<>();

        	ArmController arm = new PublishingArmController(new SimulatedArmController(),
                	published::add,
                	error -> fail(error));

        	assertEquals(ArmState.IDLE, arm.getState());

        	assertFalse(arm.transitionTo(ArmState.PICKING_UP));
        	assertTrue(published.isEmpty());

        	assertTrue(arm.transitionTo(ArmState.OBJECT_DETECTED));
        	assertTrue(arm.transitionTo(ArmState.PICKING_UP));
        	assertTrue(arm.transitionTo(ArmState.STOPPED));

        	assertEquals(List.of(ArmState.OBJECT_DETECTED, ArmState.PICKING_UP, ArmState.STOPPED),
               	 	published);
    	}

    	@Test
   	 void publicationFailureDoesNotUndoArmTransition() {
        	List<RuntimeException> errors = new ArrayList<>();

        	ArmController arm = new PublishingArmController(
                	new SimulatedArmController(),
                	state -> {
                    	throw new IllegalStateException("Publisher unavailable");
                	},
                	errors::add);

        	assertTrue(arm.transitionTo(ArmState.STOPPED));
        	assertEquals(ArmState.STOPPED, arm.getState());
        	assertEquals(1, errors.size());
    	}
}

