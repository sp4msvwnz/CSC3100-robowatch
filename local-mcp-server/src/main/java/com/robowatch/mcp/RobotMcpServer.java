
package com.robowatch.mcp;

import com.google.gson.JsonParser;
import com.robowatch.arm.ArmState;
import com.robowatch.common.RobotStatusStore;
import com.robowatch.integration.SensorStatusBridge;
import com.robowatch.integration.SimulatedArmController;
import com.robowatch.mqtt.MqttArmStatePublisher;
import com.robowatch.mqtt.MqttSensorBrokerClient;
import com.robowatch.mqtt.MqttSensorSubscriber;
import com.robowatch.temperature.TemperatureSafetyDecision;
import com.robowatch.temperature.TemperatureSafetyLimits;

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import io.modelcontextprotocol.spec.McpSchema.Tool;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/**
 * Story #16 - Local MCP server using live MQTT data.
 * @author: DIego Martinez Parra
 * @Version: 1.0
 */
public final class RobotMcpServer {

	private RobotMcpServer() {
    	}

    	public static void main(String[] args) throws Exception {

        	String brokerUri = args.length > 0
                	? args[0]
                	: "tcp://localhost:1883";

        	double warningC = Double.parseDouble(
                	System.getProperty("robotwatch.warningC", "38"));

        	double criticalC = Double.parseDouble(
                	System.getProperty("robotwatch.criticalC", "40"));

        	double pickupRange = Double.parseDouble(
                	System.getProperty("robotwatch.pickupRange", "10"));

        	// Reuse the existing RoboWatch state architecture.
        	RobotStatusStore store = new RobotStatusStore();
        	MqttSensorSubscriber subscriber = new MqttSensorSubscriber();

        	TemperatureSafetyDecision decision =
                	new TemperatureSafetyDecision(
                        	new TemperatureSafetyLimits(
                                	warningC, criticalC));

        	SensorStatusBridge bridge = new SensorStatusBridge(
                	subscriber,
                	store,
                	new SimulatedArmController(),
                	decision,
                	pickupRange,
                	Clock.systemUTC());

        	RobotSafetyStatusTool statusTool =
                	new RobotSafetyStatusTool(store);

        	MqttSensorBrokerClient sensorClient =
                	new MqttSensorBrokerClient(
                        	brokerUri,
                        	subscriber,
                        	error -> System.err.println(
                                	"Sensor MQTT: " + error.getMessage()));

        	// Subscribe separately to the actual published arm state.
        	MqttAsyncClient armClient = new MqttAsyncClient(
                	brokerUri,
                	MqttClient.generateClientId(),
                	new MemoryPersistence());

        	armClient.setCallback(new MqttCallbackExtended() {

            	@Override
            	public void connectComplete(
                    	boolean reconnect, String serverURI) {

                	try {
                    	armClient.subscribe(
                            	MqttArmStatePublisher.TOPIC, 1);
                	} catch (Exception error) {
                    	System.err.println(
                            	"Arm subscription: " + error.getMessage());
                	}
            	}

            	@Override
            	public void connectionLost(Throwable cause) {
                	System.err.println("Arm MQTT connection lost");
            	}

            	@Override
            	public void messageArrived(
                    	String topic, MqttMessage message) {

                	try {
                    	String payload = new String(
                            	message.getPayload(),
                            	StandardCharsets.UTF_8);

                    	String name = JsonParser.parseString(payload).getAsJsonObject().get("state")
				.getAsString();

                    	statusTool.updatePublishedArmState(
                            	ArmState.valueOf(name));

                	} catch (RuntimeException error) {
                    	System.err.println(
                            	"Invalid arm message: "
                                    	+ error.getMessage());
                	}
            	}

            	@Override
            	public void deliveryComplete(IMqttDeliveryToken token) {
            	}
        	});

        	// Start MQTT clients. Connection errors go to stderr.
        	sensorClient.connect();

        	MqttConnectOptions options = new MqttConnectOptions();
        	options.setAutomaticReconnect(true);
        	options.setCleanSession(true);

		try {
			armClient.connect(options);
		} catch (org.eclipse.paho.client.mqttv3.MqttException error) {
			System.err.println("Arm MQTT unavailable: " + error.getMessage());
		}

        	// Register the exact MCP tool required by Story #16.
        	Tool definition = Tool.builder(
                	RobotSafetyStatusTool.NAME,
                	Map.of(
                        	"type", "object",
                        	"properties", Map.of(),
                        	"additionalProperties", false))
                	.description(
                        	"Read the latest available RoboWatch "
                        	+ "temperature, distance, object detection, "
                        	+ "arm state, and safety state.")
                	.build();

        	McpSyncServer server = McpServer.sync(
                	new StdioServerTransportProvider(
                       	 McpJsonDefaults.getMapper()))
                	.serverInfo("robowatch-mcp", "1.0.0")
                	.capabilities(
                        	ServerCapabilities.builder()
                                	.tools(false)
                                	.build())
                	.toolCall(
                        	definition,
                        	(exchange, request) ->
                                	CallToolResult.builder()
                                        	.addTextContent(
                                                	statusTool.getRobotSafetyStatus())
                                        	.build())
                	.build();

        	Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            	server.close();
           	 sensorClient.close();
            	bridge.close();

            	try {
                	if (armClient.isConnected()) {
                    	armClient.disconnect().waitForCompletion(1000);
               	 }
                	armClient.close();
            	} catch (Exception error) {
                	System.err.println(error.getMessage());
            	}
        	}));

        	System.err.println(
                	"RoboWatch MCP server started: "
                        	+ RobotSafetyStatusTool.NAME);

        	// Keep the STDIO server process running for its MCP client.
        	new CountDownLatch(1).await();
    	}
}

