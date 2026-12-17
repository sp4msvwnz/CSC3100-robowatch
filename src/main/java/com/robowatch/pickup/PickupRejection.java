package com.robowatch.pickup;

/**
 * Lists the possible results of a pickup safety check.
 *
 * @author Omar C
 */
public enum PickupRejection {
    NONE,
    PROXIMITY_UNAVAILABLE,
    OBJECT_OUT_OF_RANGE,
    TEMPERATURE_UNAVAILABLE,
    OVERHEATING,
    ARM_STOPPED
}
