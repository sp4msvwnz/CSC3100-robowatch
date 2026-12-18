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

mvn -DskipTests install

mvn -q -pl swing-dashboard dependency:build-classpath \
  -Dmdep.outputFile=target/classpath.txt

java -cp "swing-dashboard/target/classes:$(cat swing-dashboard/target/classpath.txt)" \
  com.robowatch.dashboard.DashboardApp 40 tcp://localhost:1883 10 10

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


For manual in-memory testing without Docker, build the project first,
then run:

```sh
java -cp "swing-dashboard/target/classes:$(cat swing-dashboard/target/classpath.txt)" \
  com.robowatch.integration.SimulatedWorkflowApp 40 10 10
```

The MQTT message, dashboard, and workflow tests can be run with:

```sh
mvn -pl sensor-arm-simulator,swing-dashboard -am \
  -Dtest=SensorMessageParserTest,MqttSensorMessageHandlerTest,MqttSensorSubscriberTest,DashboardPanelTest,RobotWorkflowIntegrationTest \
  -Dsurefire.failIfNoSpecifiedTests=false test
```

With the Docker broker and simulator running, verify the live MQTT-to-Swing
panel path with:

```sh
mvn -pl swing-dashboard -am \
  -Dtest=MqttSensorBrokerFlowIT \
  -Dsurefire.failIfNoSpecifiedTests=false test
```

## Temperature Feature Demonstration

This demonstration shows the temperature CLI publishing a reading through
MQTT and the Swing dashboard displaying an overheating warning.

### 1. Start the MQTT broker

From the repository root:

```bash
sudo docker compose -f Dockerfile/docker-compose.yml up -d --wait broker
```

If the automatic simulator is running, stop it so its readings do not
overwrite the reading entered for this demonstration:

```bash
sudo docker compose -f Dockerfile/docker-compose.yml stop simulator
```

### 2. Build the project

```bash
mvn -DskipTests install

mvn -q -pl swing-dashboard dependency:build-classpath \
  -Dmdep.outputFile=target/classpath.txt

mvn -q -pl sensor-arm-simulator dependency:build-classpath \
  -Dmdep.outputFile=target/classpath.txt
```

### 3. Start the Swing dashboard

```bash
java -cp "swing-dashboard/target/classes:$(cat swing-dashboard/target/classpath.txt)" \
  com.robowatch.dashboard.DashboardApp 75 tcp://localhost:1883 10 10
```

The first argument sets the temperature threshold to 75°C. Leave the
dashboard open.

### 4. Watch MQTT messages

In a second terminal, from the repository root:

```bash
sudo docker compose -f Dockerfile/docker-compose.yml exec broker \
  mosquitto_sub -h localhost -t robowatch/sensors/temperature -v
```

Leave this terminal open to display messages received by the broker.

### 5. Start the temperature CLI

In a third terminal, from the repository root:

```bash
java -cp "sensor-arm-simulator/target/classes:$(cat sensor-arm-simulator/target/classpath.txt)" \
  com.robowatch.temperature.TemperatureCli 75 tcp://localhost:1883
```

Enter `74`, then enter `85`.

- At 74°C, the CLI should report `Overheating: false`.
- At 85°C, the CLI should report `Overheating: true`.
- The MQTT subscriber should display each reading as a JSON message.
- The dashboard should display the temperature and show an overheating
  warning for 85°C.

### 6. Run the temperature tests

```bash
mvn -pl common \
  -Dtest=SafetyMonitorTest,OverheatingStopTest test
```

These tests check the temperature threshold and stop-request behavior.

### 7. Stop the services

Press `Ctrl+D` to exit the temperature CLI and `Ctrl+C` to stop the MQTT
subscriber. When the team is finished demonstrating Docker, run:

```bash
sudo docker compose -f Dockerfile/docker-compose.yml down
```




## TEAM

- Diego Martinez Parra
- Tommy Phan
- Omar Coleman
