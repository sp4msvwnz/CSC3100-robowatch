## RoboWatch


## Description

RoboWatch is a Java application for a robotic arm that uses MQTT proximity and temperature sensor data to model object detection, safe pickup work, overheating alerts, and a live Swing dashboard.

## Run the MQTT dashboard and Docker simulator

The Swing dashboard subscribes to proximity and temperature readings from the
MQTT broker. The Docker simulator publishes test data; it does not use physical
sensors or control real hardware. See [the MQTT message contract](docs/mqtt-message-contract.md)
for topics and payloads.

```sh
docker compose -f Dockerfile/docker-compose.yml up -d --wait
mvn -DskipTests package
mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes:$(cat target/classpath.txt)" com.robowatch.dashboard.DashboardApp 40 tcp://localhost:1883 10 10
```

The arguments are the temperature warning threshold in Celsius, broker URI,
pickup range, and stale-reading timeout in seconds. With these example values,
the simulator cycles through detected and out-of-range proximity readings,
safe temperatures, and an overheating temperature. Stop the containers with:

```sh
docker compose -f Dockerfile/docker-compose.yml down
```

To observe stale and disconnected states, stop the simulator and wait for the
configured timeout, or stop the broker:

```sh
docker compose -f Dockerfile/docker-compose.yml stop simulator
docker compose -f Dockerfile/docker-compose.yml stop broker
```

For manual in-memory testing without Docker, run
`com.robowatch.integration.SimulatedWorkflowApp 40 10 10` after building.

The MQTT message, dashboard, and workflow tests can be run with:

```sh
mvn -Dtest=SensorMessageParserTest,MqttSensorMessageHandlerTest,MqttSensorSubscriberTest,DashboardPanelTest,RobotWorkflowIntegrationTest test
```

With the Docker broker and simulator running, verify the live MQTT-to-Swing
panel path with:

```sh
mvn -Dtest=MqttSensorBrokerFlowIT test
```

## TEAM

- Diego Martinez Parra
- Tommy Phan
- Omar Coleman
