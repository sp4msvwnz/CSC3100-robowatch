## RoboWatch

RoboWatch is a Java application for a robotic arm. It uses MQTT proximity and
temperature sensor data to model object detection, safe pickup work,
overheating alerts, and a live Swing dashboard.

## Dashboard

The operator dashboard displays the latest proximity and temperature readings,
object detection status and count, MQTT connection state, and temperature
safety warnings. Its `DashboardPanel.updateStatus` method is the integration
point for the MQTT subscriber; sensor subscription and message validation are
implemented separately.

The temperature warning limit is supplied to `DashboardPanel` in Celsius. The
standalone demo currently uses a 60 °C default.

## Build and test

Requires Java 17 or newer and Maven.

```sh
mvn test
```

Compile and launch the standalone dashboard with:

```sh
mvn compile
java -cp target/classes com.robowatch.dashboard.DashboardApp
```

## Team

- Diego Martinez Parra
- Tommy Phan
- Omar Coleman
