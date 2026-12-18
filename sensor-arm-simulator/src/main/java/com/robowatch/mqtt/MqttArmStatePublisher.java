
package com.robowatch.mqtt;

import com.robowatch.arm.ArmState;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;

import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Publishes successful arm-state changes over MQTT.
 *
 * Story #12 - Task #42.
 * @Author: Diego MArtinez Parra
 * @Version: 1.0
 */
public final class MqttArmStatePublisher implements AutoCloseable {
	public static final String TOPIC = "robowatch/arm/state";

    	private final MqttClient client;

    	public MqttArmStatePublisher(String brokerUri)
            	throws MqttException {

        	client = new MqttClient(
                	brokerUri,
                	MqttClient.generateClientId(),
                	new MemoryPersistence());

        	client.connect();
    	}

   	 public synchronized void publish(ArmState state)
            	throws MqttException {

        	Objects.requireNonNull(state, "state");

        	String payload = "{\"state\":\""
                	+ state.name()
                	+ "\",\"timestamp\":\""
                	+ Instant.now()
                	+ "\"}";

        	client.publish(
                	TOPIC,
                	payload.getBytes(StandardCharsets.UTF_8),
                	1,
                	false);
    	}

    	@Override
    	public synchronized void close() throws MqttException {
        	if (client.isConnected()) {
            	client.disconnect();
        	}
        	client.close();
    }
}

