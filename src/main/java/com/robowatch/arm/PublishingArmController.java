
package com.robowatch.arm;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Reports successful arm-state transitions.
 *
 * Story #12 - Task #42.
 * @Author: Diego MArtinez PArra
 * @Version: 1.0
 */
public final class PublishingArmController implements ArmController {
	private final ArmController delegate;
    	private final Consumer<ArmState> onStateChange;
    	private final Consumer<RuntimeException> errorHandler;

    	public PublishingArmController(
            	ArmController delegate,
            	Consumer<ArmState> onStateChange,
            	Consumer<RuntimeException> errorHandler) {

        	this.delegate = Objects.requireNonNull(delegate);
        	this.onStateChange = Objects.requireNonNull(onStateChange);
        	this.errorHandler = Objects.requireNonNull(errorHandler);
    	}

    	@Override
    	public synchronized ArmState getState() { return delegate.getState(); }

    	@Override
    	public synchronized boolean transitionTo(ArmState nextState) {
        	boolean changed = delegate.transitionTo(nextState);

        	if (changed) {
            	try {
                	onStateChange.accept(delegate.getState());
            	} catch (RuntimeException error) {
                	errorHandler.accept(error);
            	}
        	}

        	return changed;
    	}
}

