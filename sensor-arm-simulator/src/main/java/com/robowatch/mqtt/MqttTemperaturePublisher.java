package com.robowatch.mqtt;
import com.google.gson.JsonObject;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import java.nio.charset.StandardCharsets;


public final class MqttTemperaturePublisher implements AutoCloseable {
    public static final String TOPIC = MqttSensorMessageHandler.TEMPERATURE_TOPIC;

    private final MqttClient client;

    public MqttTemperaturePublisher(String brokerUri) throws MqttException {
        client = new MqttClient(brokerUri, MqttClient.generateClientId(), new MemoryPersistence());
        client.setTimeToWait(10_000);
    }

    public void publish(double temperatureC) throws MqttException {

         if (!Double.isFinite(temperatureC)) {
            throw new IllegalArgumentException("Temperature must be finite.");
    }

         JsonObject payload = new JsonObject();
         payload.addProperty("value", temperatureC);

         if (!client.isConnected()) {
             MqttConnectOptions options = new MqttConnectOptions();
             options.setConnectionTimeout(5);
             client.connect(options);
    }

        client.publish(TOPIC, payload.toString().getBytes(StandardCharsets.UTF_8), 1, false);
}

    @Override
    public void close() throws MqttException {
        try {
            if (client.isConnected()) {
                client.disconnect();
            }
        } finally {
            client.close();
        }
    }
}


