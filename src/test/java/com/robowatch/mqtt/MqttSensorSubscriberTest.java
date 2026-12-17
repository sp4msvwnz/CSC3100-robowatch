package com.robowatch.mqtt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests sensor status updates and subscriber notifications.
 *
 * @author Omar C
 */
class MqttSensorSubscriberTest {
    @Test
    void startsUnavailableAndPreservesValidValuesAfterInvalidInput() {
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        assertNull(subscriber.status().proximity());
        assertFalse(subscriber.status().connected());
        subscriber.connectionChanged(true);
        subscriber.acceptProximity(10);
        subscriber.acceptTemperature(25);
        assertThrows(IllegalArgumentException.class, () -> subscriber.acceptProximity(-1));
        assertThrows(IllegalArgumentException.class, () -> subscriber.acceptTemperature(Double.NaN));
        assertEquals(new RobotStatus(10.0, 25.0, true, 1, 1), subscriber.status());
        subscriber.connectionChanged(false);
        assertFalse(subscriber.status().connected());
    }

    @Test
    void observersReceiveEveryValidSampleIncludingRepeatedValues() {
        MqttSensorSubscriber subscriber = new MqttSensorSubscriber();
        List<RobotStatus> updates = new ArrayList<>();
        PropertyChangeListener observer = event -> updates.add((RobotStatus) event.getNewValue());
        subscriber.addStatusListener(observer);
        subscriber.acceptTemperature(25);
        subscriber.acceptTemperature(25);
        assertThrows(IllegalArgumentException.class, () -> subscriber.acceptTemperature(Double.NaN));
        subscriber.removeStatusListener(observer);
        subscriber.acceptTemperature(26);
        assertEquals(List.of(new RobotStatus(null, 25.0, false, 0, 1),
                new RobotStatus(null, 25.0, false, 0, 2)), updates);
    }
}
