# Simulated workflow and MQTT dashboard

The manual workflow described here uses in-memory samples. The broker-backed
dashboard and Docker test simulator are documented in the root README and
[MQTT message contract](mqtt-message-contract.md). Neither simulator uses
physical sensors or controls real hardware.

## Run the window

With Java 17 or newer and Maven installed:

```sh
mvn compile
java -cp target/classes com.robowatch.integration.SimulatedWorkflowApp 40 10 30
```

The arguments are the temperature threshold in Celsius, the maximum pickup
distance, and the number of seconds before a reading becomes stale. These
example values are not real-world safety limits.

Click **Connect simulation**, enter a proximity and temperature, and send each
value. For example, with the arguments above, `5` and `30` allow a simulated
pickup; `15` is out of range and `41` is overheating. Click **Request simulated
pickup** to check the conditions. Disconnecting or allowing readings to become
stale stops an active simulated pickup. Resetting the stopped arm does not make
unsafe readings safe.

On this Mac, if Maven uses the Homebrew JDK whose font library fails to load,
select the installed Temurin JDK first:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
export PATH="$JAVA_HOME/bin:$PATH"
```

## Workflow behavior

Manual samples pass through the observable in-memory subscriber. A shared
snapshot tracks each reading, freshness, connection, detection, and event
count. The dashboard and pickup checks use the same temperature strategy.
The workflow checks safety after updates and on a periodic timer, and rejects
unknown or stale data. Identical repeated samples refresh their timestamps.
After a disconnection, both sensors need new readings. A detection after
unknown or stale proximity starts a new detection event.

The timer is best-effort: JVM scheduling can delay a check, so this simulation
must not be used to protect hardware. Window closure stops the timer and
removes the observer.

## Actual verification results

Run on 2026-12-16 with Temurin Java 25:

| Command | Result |
|---|---|
| `mvn test` | Passed: 37 tests, 0 failures, 0 errors, 1 skipped |
| `mvn -Dtest=MqttSensorBrokerFlowIT test` (with Compose services running) | Passed: 1 test; Docker simulator MQTT messages reached the Swing dashboard panel |
| `docker compose -f Dockerfile/docker-compose.yml config` | Passed |
| `sh -n Dockerfile/simulator.sh` | Passed |
| `docker compose -f Dockerfile/docker-compose.yml up -d --wait` | Passed: broker healthy and simulator running |

The JUnit suite covers JSON parsing and routing, invalid-message handling,
dashboard readings and warnings, detection transitions/counts, stale readings,
and simulated subscriber-connection loss. The external MCP integration test is
skipped. `MqttSensorBrokerFlowIT` used the running Docker simulator and broker;
it observed live sensor messages through the MQTT client, workflow, and Swing
dashboard panel in headless mode. The visible JFrame was not visually inspected.

| Scenario | Expected | Actual |
| --- | --- | --- |
| Valid MQTT payloads | Current proximity and temperature reach the dashboard | Passed in live Docker simulator integration test |
| Detection and threshold changes | Detection event count increments; above-threshold temperature warns | Passed in live Docker simulator integration test |
| Stale or missing sensor data | Last reading is marked stale or unavailable | Passed in JUnit workflow/dashboard tests |
| Simulated subscriber disconnect | Dashboard shows disconnected and unavailable readings | Passed in JUnit workflow tests |
| Docker broker + simulator + Swing dashboard panel | Live MQTT updates reach rendered dashboard state | Passed by `MqttSensorBrokerFlowIT` |
