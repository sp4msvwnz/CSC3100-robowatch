
package com.robowatch.mqtt;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.Instant;
import java.util.Objects;

/**
 * Shares validated sensor status with the workflow.
 *
 * @author Omar C
 */
public final class MqttSensorSubscriber {

    public static final String STATUS_PROPERTY = "status";

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    private RobotStatus status = RobotStatus.unavailable();

    public synchronized RobotStatus status() {
        return status;
    }

    public void addStatusListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(
                STATUS_PROPERTY,
                Objects.requireNonNull(listener, "listener"));
    }

    public void removeStatusListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener(
                STATUS_PROPERTY,
                Objects.requireNonNull(listener, "listener"));
    }

    public synchronized void connectionChanged(boolean connected) {
        update(new RobotStatus(
                status.proximity(),
                status.temperatureC(),
                connected,
                status.proximityRevision(),
                status.temperatureRevision(),
                status.temperaturePublishedAt()));
    }

    public synchronized void acceptProximity(double proximity) {
        update(new RobotStatus(
                proximity,
                status.temperatureC(),
                status.connected(),
                Math.incrementExact(status.proximityRevision()),
                status.temperatureRevision(),
                status.temperaturePublishedAt()));
    }

    public synchronized void acceptTemperature(double temperatureC) {
        acceptTemperature(temperatureC, null);
    }

    public synchronized void acceptTemperature(
            double temperatureC, Instant publishedAt) {

        update(new RobotStatus(
                status.proximity(),
                temperatureC,
                status.connected(),
                status.proximityRevision(),
                Math.incrementExact(status.temperatureRevision()),
                publishedAt));
    }

    private void update(RobotStatus next) {
        RobotStatus previous = status;
        status = next;

        changes.firePropertyChange(
                STATUS_PROPERTY, previous, next);
    }
}

