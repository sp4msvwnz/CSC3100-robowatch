## RoboWatch


## Description

RoboWatch is a Java application for a robotic arm that uses MQTT proximity and temperature sensor data to model object detection, safe pickup work, overheating alerts, and a life Swing dashboard.

## Run the dashboard simulation

The simulation sends manually entered proximity and temperature readings through the sensor workflow to the dashboard. It uses an in-memory subscriber; it does not connect to a real MQTT broker or physical sensors.

Build the project and launch the simulation with a temperature threshold, pickup range, and stale-reading timeout (seconds):

```sh
mvn -DskipTests package
java -cp target/classes com.robowatch.integration.SimulatedWorkflowApp 40 10 10
```

In the window, connect the simulation, enter `5` for proximity and `39` for temperature, and send both readings to see the current values on the dashboard. Sending `40` for temperature shows the overheating warning at the configured threshold. Readings are shown as stale after 10 seconds without a new sample, and disconnecting makes them unavailable.

The dashboard and end-to-end simulation tests can be run with:

```sh
mvn -Dtest=DashboardPanelTest,RobotWorkflowIntegrationTest test
```

## TEAM

- Diego Martinez Parra
- Tommy Phan
- Omar Coleman
