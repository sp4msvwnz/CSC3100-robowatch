package com.robowatch.mqtt;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Consumer;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Connects to an MQTT broker and subscribes to sensor updates.
 *
 * @author Omar C
 */
public final class MqttSensorBrokerClient implements AutoCloseable {
    private final MqttAsyncClient client;
    private final MqttSensorSubscriber subscriber;
    private final MqttSensorMessageHandler messageHandler;
    private final Consumer<RuntimeException> errorHandler;
    private volatile boolean closed;

    public MqttSensorBrokerClient(String brokerUri, MqttSensorSubscriber subscriber,
                                  Consumer<RuntimeException> errorHandler) throws MqttException {
        this.subscriber = Objects.requireNonNull(subscriber, "subscriber");
        this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler");
        this.messageHandler = new MqttSensorMessageHandler(subscriber, errorHandler);
        this.client = new MqttAsyncClient(Objects.requireNonNull(brokerUri, "brokerUri"),
                MqttClient.generateClientId(), new MemoryPersistence());
        this.client.setCallback(new MqttCallbackExtended() {
            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                onConnected();
            }

            @Override
            public void connectionLost(Throwable cause) {
                if (!closed) {
                    MqttSensorBrokerClient.this.subscriber.connectionChanged(false);
                    report("MQTT connection lost", cause);
                }
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) {
                messageHandler.handle(topic, new String(message.getPayload(), StandardCharsets.UTF_8));
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
            }
        });
    }

    public void connect() throws MqttException {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(5);
        options.setKeepAliveInterval(20);
        client.connect(options, null, new IMqttActionListener() {
            @Override
            public void onSuccess(IMqttToken token) {
            }

            @Override
            public void onFailure(IMqttToken token, Throwable cause) {
                if (!closed) {
                    subscriber.connectionChanged(false);
                    report("Unable to connect to MQTT broker", cause);
                }
            }
        });
    }

    private void onConnected() {
        if (closed) {
            return;
        }
        subscriber.connectionChanged(true);
        try {
            client.subscribe(
                    new String[]{MqttSensorMessageHandler.PROXIMITY_TOPIC, MqttSensorMessageHandler.TEMPERATURE_TOPIC},
                    new int[]{1, 1}, null, new IMqttActionListener() {
                        @Override
                        public void onSuccess(IMqttToken token) {
                        }

                        @Override
                        public void onFailure(IMqttToken token, Throwable cause) {
                            if (!closed) {
                                subscriber.connectionChanged(false);
                                report("Unable to subscribe to MQTT sensor topics", cause);
                            }
                        }
                    });
        } catch (MqttException error) {
            subscriber.connectionChanged(false);
            report("Unable to subscribe to MQTT sensor topics", error);
        }
    }

    private void report(String message, Throwable cause) {
        String detail = cause == null || cause.getMessage() == null ? "unknown cause" : cause.getMessage();
        errorHandler.accept(new IllegalStateException(message + ": " + detail, cause));
    }

    @Override
    public void close() {
        closed = true;
        try {
            if (client.isConnected()) {
                client.disconnect().waitForCompletion(1_000);
            }
            client.close();
        } catch (MqttException error) {
            errorHandler.accept(new IllegalStateException("Unable to close MQTT client", error));
        } finally {
            subscriber.connectionChanged(false);
        }
    }
}
